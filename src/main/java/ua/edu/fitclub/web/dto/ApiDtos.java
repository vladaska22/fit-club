package ua.edu.fitclub.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import ua.edu.fitclub.constant.ValidationLimits;

import java.time.LocalDateTime;
import java.util.Map;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record PersonRequest(@NotBlank @Size(max = ValidationLimits.PERSON_NAME) String name,
                                @NotBlank @Email @Size(max = ValidationLimits.EMAIL) String email) {
    }

    public record PersonResponse(Long id, String name, String email) {
    }

    public record SessionRequest(@NotBlank @Size(max = ValidationLimits.SESSION_NAME) String name,
                                 @NotNull @Positive Long trainerId,
                                 @NotNull LocalDateTime startsAt, @Positive int durationMinutes,
                                 @Positive int capacity) {
    }

    public record SessionResponse(Long id, String name, Long trainerId, String trainerName, LocalDateTime startsAt,
                                  int durationMinutes, int capacity, String status) {
    }

    public record EnrollmentRequest(@NotNull @Positive Long memberId) {
    }

    public record EnrollmentResponse(Long id, Long sessionId, Long memberId, String status) {
    }

    public record RuleRequest(@NotBlank @Size(max = ValidationLimits.RULE_NAME) String name,
                              @NotBlank @Size(max = ValidationLimits.RULE_EXPRESSION) String expression) {
    }

    public record RuleUpdateRequest(@NotBlank @Size(max = ValidationLimits.RULE_EXPRESSION) String expression) {
    }

    public record RuleResponse(Long id, String name, String expression) {
    }

    public record EvaluationRequest(@NotNull Map<String, Object> facts) {
    }

    public record EvaluationResponse(Object result) {
    }
}
