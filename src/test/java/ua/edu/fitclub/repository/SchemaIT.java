package ua.edu.fitclub.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ua.edu.fitclub.domain.ClassSession;
import ua.edu.fitclub.domain.Member;
import ua.edu.fitclub.domain.Trainer;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers(disabledWithoutDocker = true)
class SchemaIT {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    @Autowired
    TrainerRepository trainers;
    @Autowired
    MemberRepository members;
    @Autowired
    ClassSessionRepository sessions;
    @Autowired
    org.springframework.jdbc.core.JdbcTemplate jdbc;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void flywaySchemaEnforcesUniqueAndForeignKeyConstraints() {
        Trainer trainer = trainers.saveAndFlush(new Trainer("Trainer", "same@example.test"));
        assertThrows(DataIntegrityViolationException.class,
                () -> trainers.saveAndFlush(new Trainer("Duplicate", "same@example.test")));
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("""
                insert into class_sessions(name, trainer_id, starts_at, duration_minutes, capacity, status)
                values ('Invalid', -10, now() + interval '1 day', 45, 10, 'SCHEDULED')
                """));
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        sessions.saveAndFlush(new ClassSession("Yoga", trainer, start, 60, 8));
        assertThrows(DataIntegrityViolationException.class, () -> jdbc.update("""
                insert into class_sessions(name, trainer_id, starts_at, duration_minutes, capacity, status)
                values (?, ?, ?, ?, ?, 'SCHEDULED')
                """, "Overlap", trainer.getId(), Timestamp.valueOf(start.plusMinutes(30)), 45, 8));
        assertTrue(trainers.existsById(trainer.getId()));
        assertEquals(0, members.count());
    }
}
