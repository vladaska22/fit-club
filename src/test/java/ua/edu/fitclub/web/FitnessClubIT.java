package ua.edu.fitclub.web;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDateTime;
import ua.edu.fitclub.constant.RuleNames;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "fitclub.admin.password=test-admin-password")
@Testcontainers(disabledWithoutDocker = true)
class FitnessClubIT {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    @Value("${local.server.port}")
    int port;

    @BeforeEach
    void setPort() {
        RestAssured.port = port;
    }

    @Test
    void completesEnrollmentLifecycleOverHttp() {
        long trainerId = create("/api/trainers", """
                {"name":"Trainer","email":"trainer-%s@example.test"}
                """.formatted(System.nanoTime()));
        long memberId = create("/api/members", """
                {"name":"Member","email":"member-%s@example.test"}
                """.formatted(System.nanoTime()));
        long sessionId = create("/api/sessions", sessionJson(trainerId));
        given().contentType("application/json").body("{\"memberId\":" + memberId + "}")
                .post("/api/sessions/" + sessionId + "/enrollments").then().statusCode(201).header("Location", notNullValue());
        given().get("/api/sessions?trainerId=" + trainerId + "&status=SCHEDULED").then().statusCode(200).body("size()", is(1));
        given().post("/api/sessions/" + sessionId + "/complete").then().statusCode(200).body("status", equalTo("COMPLETED"));
    }

    @Test
    void rejectsDuplicateEnrollmentAndEnrollmentAfterCancellation() {
        long trainerId = create("/api/trainers", "{\"name\":\"Trainer\",\"email\":\"negative-" + System.nanoTime() + "@example.test\"}");
        long memberId = create("/api/members", "{\"name\":\"Member\",\"email\":\"negative-" + System.nanoTime() + "@example.test\"}");
        long sessionId = create("/api/sessions", sessionJson(trainerId));
        String path = "/api/sessions/" + sessionId + "/enrollments";
        String enrollment = "{\"memberId\":" + memberId + "}";
        Number ruleId = given().auth().preemptive().basic("admin", "test-admin-password")
                .contentType("application/json")
                .body("{\"name\":\"" + RuleNames.ENROLLMENT_ALLOWED + "\",\"expression\":\"false\"}")
                .post("/api/rules").then().statusCode(201).extract().path("id");
        given().contentType("application/json").body(enrollment).post(path).then().statusCode(409);
        given().get("/api/sessions/" + sessionId).then().statusCode(200).body("status", equalTo("SCHEDULED"));
        given().auth().preemptive().basic("admin", "test-admin-password")
                .contentType("application/json").body("{\"expression\":\"true\"}")
                .put("/api/rules/" + ruleId.longValue()).then().statusCode(200);
        given().contentType("application/json").body(enrollment).post(path).then().statusCode(201);
        given().contentType("application/json").body(enrollment).post(path).then().statusCode(409);
        given().get("/api/sessions/" + sessionId).then().statusCode(200).body("status", equalTo("SCHEDULED"));
        given().post("/api/sessions/" + sessionId + "/cancel").then().statusCode(200);
        given().contentType("application/json").body(enrollment).post(path).then().statusCode(409);
        given().auth().preemptive().basic("admin", "test-admin-password")
                .delete("/api/rules/" + ruleId.longValue()).then().statusCode(204);
    }

    @Test
    void rejectsMalformedRuleOverHttp() {
        given().contentType("application/json")
                .body("{\"name\":\"unauthorized\",\"expression\":\"true\"}")
                .post("/api/rules").then().statusCode(401);
        given().contentType("application/json")
                .auth().preemptive().basic("admin", "test-admin-password")
                .body("{\"name\":\"bad-" + System.nanoTime() + "\",\"expression\":\"order.total >\"}")
                .post("/api/rules").then().statusCode(400).body("title", equalTo("Invalid request"));
    }

    @Test
    void administratorCanManageAndEvaluateRulesOverHttp() {
        String name = "discount-" + System.nanoTime();
        Number id = given().auth().preemptive().basic("admin", "test-admin-password")
                .contentType("application/json")
                .body("{\"name\":\"" + name + "\",\"expression\":\"order.total > 1000 ? 0.1 : 0\"}")
                .post("/api/rules").then().statusCode(201).extract().path("id");
        given().auth().preemptive().basic("admin", "test-admin-password")
                .contentType("application/json").body("{\"expression\":\"order.total > 1000 ? 0.2 : 0\"}")
                .put("/api/rules/" + id.longValue()).then().statusCode(200);
        given().auth().preemptive().basic("admin", "test-admin-password")
                .contentType("application/json").body("{\"facts\":{\"order\":{\"total\":1200}}}")
                .post("/api/rules/" + name + "/evaluate").then().statusCode(200).body("result", equalTo(0.2f));
        given().auth().preemptive().basic("admin", "test-admin-password")
                .get("/api/rules?name=" + name).then().statusCode(200).body("size()", is(1));
        given().auth().preemptive().basic("admin", "test-admin-password")
                .delete("/api/rules/" + id.longValue()).then().statusCode(204);
    }

    private long create(String path, String json) {
        Number id = given().contentType("application/json").body(json).post(path).then().statusCode(201)
                .header("Location", notNullValue()).extract().path("id");
        return id.longValue();
    }

    private String sessionJson(long trainerId) {
        return "{\"name\":\"Yoga\",\"trainerId\":" + trainerId + ",\"startsAt\":\""
                + LocalDateTime.now().plusDays(3).withNano(0) + "\",\"durationMinutes\":60,\"capacity\":8}";
    }
}
