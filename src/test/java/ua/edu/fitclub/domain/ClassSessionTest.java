package ua.edu.fitclub.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClassSessionTest {
    private ClassSession session() {
        return new ClassSession("Yoga", new Trainer("A", "a@example.test"),
                LocalDateTime.now().plusDays(1), 60, 10);
    }

    @Test
    void scheduledSessionCanCompleteOnlyOnce() {
        ClassSession session = session();
        session.complete();
        assertEquals(SessionStatus.COMPLETED, session.getStatus());
        assertThrows(IllegalStateException.class, session::cancel);
    }

    @Test
    void scheduledSessionCanBeCancelled() {
        ClassSession session = session();
        session.cancel();
        assertEquals(SessionStatus.CANCELLED, session.getStatus());
        assertThrows(IllegalStateException.class, session::complete);
    }
}
