package ua.edu.fitclub.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.edu.fitclub.domain.ClassSession;
import ua.edu.fitclub.domain.Member;
import ua.edu.fitclub.domain.Trainer;
import ua.edu.fitclub.repository.ClassSessionRepository;
import ua.edu.fitclub.repository.EnrollmentRepository;
import ua.edu.fitclub.repository.MemberRepository;
import ua.edu.fitclub.repository.UserRuleRepository;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {
    @Mock
    ClassSessionRepository sessions;
    @Mock
    MemberRepository members;
    @Mock
    EnrollmentRepository enrollments;
    @Mock
    UserRuleRepository userRules;

    @Test
    void rejectsEnrollmentInsideTwoHourCutoff() {
        arrangeSession(LocalDateTime.now().plusHours(1), 8);

        assertThrows(IllegalStateException.class, () -> service().enroll(1L, 2L));
        verify(enrollments, never()).save(any());
    }

    @Test
    void rejectsEnrollmentWhenSessionIsFull() {
        arrangeSession(LocalDateTime.now().plusHours(4), 1);
        when(enrollments.findBySessionIdAndMemberId(1L, 2L)).thenReturn(Optional.empty());
        when(sessions.countActive(1L)).thenReturn(1L);

        assertThrows(IllegalStateException.class, () -> service().enroll(1L, 2L));
        verify(enrollments, never()).save(any());
    }

    private void arrangeSession(LocalDateTime startsAt, int capacity) {
        ClassSession session = new ClassSession("Yoga", new Trainer("Trainer", "trainer@example.test"),
                startsAt, 60, capacity);
        when(sessions.lockForEnrollment(1L)).thenReturn(Optional.of(session));
        when(members.findById(2L)).thenReturn(Optional.of(new Member("Member", "member@example.test")));
    }

    private EnrollmentService service() {
        return new EnrollmentService(sessions, members, enrollments, new UserRuleService(userRules));
    }
}
