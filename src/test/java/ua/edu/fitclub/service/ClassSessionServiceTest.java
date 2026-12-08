package ua.edu.fitclub.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.edu.fitclub.domain.ClassSession;
import ua.edu.fitclub.domain.SessionStatus;
import ua.edu.fitclub.domain.Trainer;
import ua.edu.fitclub.repository.ClassSessionRepository;
import ua.edu.fitclub.repository.EnrollmentRepository;
import ua.edu.fitclub.repository.TrainerRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClassSessionServiceTest {
    @Mock
    ClassSessionRepository sessions;
    @Mock
    TrainerRepository trainers;
    @Mock
    EnrollmentRepository enrollments;

    @Test
    void rejectsOverlappingSessionsForTrainer() {
        Trainer trainer = new Trainer("Trainer", "trainer@example.test");
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        when(trainers.findById(1L)).thenReturn(Optional.of(trainer));
        when(sessions.findAllByTrainerIdAndStatus(1L, SessionStatus.SCHEDULED))
                .thenReturn(List.of(new ClassSession("Existing", trainer, start, 60, 8)));

        ClassSessionService service = new ClassSessionService(sessions, trainers, enrollments);

        assertThrows(IllegalStateException.class, () -> service.create("Overlap", 1L, start.plusMinutes(30), 45, 8));
        verify(sessions, never()).save(any(ClassSession.class));
    }

    @Test
    void rejectsCapacityReductionBelowCurrentEnrollment() {
        Trainer trainer = new Trainer("Trainer", "trainer@example.test");
        ClassSession session = new ClassSession("Yoga", trainer, LocalDateTime.now().plusDays(1), 60, 8);
        when(sessions.findDetailedById(1L)).thenReturn(Optional.of(session));
        when(trainers.findById(1L)).thenReturn(Optional.of(trainer));
        when(sessions.countActive(1L)).thenReturn(5L);

        ClassSessionService service = new ClassSessionService(sessions, trainers, enrollments);

        assertThrows(IllegalStateException.class,
                () -> service.update(1L, "Yoga", 1L, LocalDateTime.now().plusDays(1), 60, 4));
    }
}
