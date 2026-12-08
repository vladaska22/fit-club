# Fitness club API

Spring Boot REST API for trainers, members, class sessions, enrollments, and administrator-managed SpEL rules. Run with PostgreSQL (`DB_URL`, `DB_USER`, `DB_PASSWORD`) and set `FITCLUB_ADMIN_PASSWORD` (optionally `FITCLUB_ADMIN_USERNAME`); Flyway is the only schema manager. `mvn test` runs unit tests and `mvn verify` also runs Testcontainers integration and HTTP tests.

## Design choices

This uses a **Rich Domain Model** for session state: `ClassSession.complete()` and `cancel()` enforce legal transitions; services orchestrate persistence and cross-entity rules. There is no status setter or endpoint for arbitrary status changes. Business-rule violations return **409 Conflict**, while malformed input (including invalid SpEL syntax) returns 400. Validation reports invalid field names. Responses use Problem Details and never expose SQL or stack traces.

API payloads and responses are records, translated in `ApiMapper`; controllers only validate/route service calls. Enrollment guards and transaction boundaries live in services. Sessions use `@Version`; enrollment takes an optimistic force-increment lock so simultaneous bookings cannot exceed capacity. PostgreSQL additionally enforces foreign keys, uniqueness, positive values, and non-overlapping scheduled trainer sessions.

SpEL rules are parsed when saved and evaluated against request facts using `SimpleEvaluationContext.forReadOnlyDataBinding()`. This deliberately permits data reads only—not type references, constructors, or method calls. The bounded Caffeine cache stores parsed expressions, not results, so changing facts cannot return stale decisions; expression text is the cache key, so edits naturally use the new expression. `enrollment.allowed` is an optional boolean rule applied to enrollments; other named rules can be evaluated through `POST /api/rules/{name}/evaluate`.

Rule endpoints require HTTP Basic authentication with the configured in-memory `ADMIN` account; terminate TLS at the deployment boundary. The administrator credential is supplied by environment configuration and is never stored in the database.
