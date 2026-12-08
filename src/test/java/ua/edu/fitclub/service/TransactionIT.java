package ua.edu.fitclub.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ua.edu.fitclub.domain.EnrollmentStatus;
import ua.edu.fitclub.domain.Trainer;
import ua.edu.fitclub.domain.SessionStatus;
import ua.edu.fitclub.repository.ClassSessionRepository;
import ua.edu.fitclub.repository.EnrollmentRepository;
import ua.edu.fitclub.repository.TrainerRepository;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "fitclub.admin.password=test-admin-password")
@Testcontainers(disabledWithoutDocker = true)
class TransactionIT {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    @Autowired
    TrainerService trainerService;
    @Autowired
    ClassSessionService sessionService;
    @Autowired
    TrainerRepository trainers;
    @Autowired
    EnrollmentRepository enrollments;
    @Autowired
    ClassSessionRepository sessions;
    @Autowired
    MemberService memberService;
    @Autowired
    EnrollmentService enrollmentService;

    @Test
    void rejectedDeleteRollsBackAndLeavesReferencedTrainerIntact() {
        Trainer trainer = trainerService.create("Trainer", "rollback-" + System.nanoTime() + "@example.test");
        var session = sessionService.create("Yoga", trainer.getId(), LocalDateTime.now().plusDays(2), 60, 8);
        assertThrows(DataIntegrityViolationException.class, () -> trainerService.delete(trainer.getId()));
        assertTrue(trainers.existsById(trainer.getId()));
        assertTrue(sessions.existsById(session.getId()));
    }

    @Test
    void rejectedStateTransitionLeavesPersistedStateUnchanged() {
        Trainer trainer = trainerService.create("Trainer", "state-" + System.nanoTime() + "@example.test");
        var session = sessionService.create("Yoga", trainer.getId(), LocalDateTime.now().plusDays(2), 60, 8);
        sessionService.complete(session.getId());
        assertThrows(IllegalStateException.class, () -> sessionService.cancel(session.getId()));
        assertEquals(SessionStatus.COMPLETED, sessions.findDetailedById(session.getId()).orElseThrow().getStatus());
    }

    @Test
    void cancellingSessionCancelsAllStoredEnrollments() {
        Trainer trainer = trainerService.create("Trainer", "cancel-" + System.nanoTime() + "@example.test");
        var firstMember = memberService.create("First", "first-" + System.nanoTime() + "@example.test");
        var secondMember = memberService.create("Second", "second-" + System.nanoTime() + "@example.test");
        var session = sessionService.create("Yoga", trainer.getId(), LocalDateTime.now().plusDays(2), 60, 8);
        enrollmentService.enroll(session.getId(), firstMember.getId());
        enrollmentService.enroll(session.getId(), secondMember.getId());

        sessionService.cancel(session.getId());

        assertEquals(2, enrollments.findAllBySessionId(session.getId()).size());
        assertTrue(enrollments.findAllBySessionId(session.getId()).stream()
                .allMatch(enrollment -> enrollment.getStatus() == EnrollmentStatus.CANCELLED));
    }
}
