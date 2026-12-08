package ua.edu.fitclub.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ua.edu.fitclub.constant.RuleNames;
import ua.edu.fitclub.domain.ClassSession;
import ua.edu.fitclub.domain.SessionStatus;
import ua.edu.fitclub.domain.Trainer;
import ua.edu.fitclub.domain.UserRule;
import ua.edu.fitclub.repository.ClassSessionRepository;
import ua.edu.fitclub.repository.UserRuleRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AutomaticSessionCompletionTest {
    @Mock
    ClassSessionRepository sessions;
    @Mock
    UserRuleRepository rules;

    @Test
    void completesEndedSessionWhenRuleMatches() {
        ClassSession session = endedSession();
        when(sessions.findAllByStatus(SessionStatus.SCHEDULED)).thenReturn(List.of(session));
        when(rules.findByName(RuleNames.SESSION_AUTO_COMPLETE))
                .thenReturn(Optional.of(new UserRule(RuleNames.SESSION_AUTO_COMPLETE, "session.endsAt < now")));

        service().completeSessionsMatchingRule();

        assertEquals(SessionStatus.COMPLETED, session.getStatus());
    }

    @Test
    void leavesSessionScheduledWhenRuleDoesNotMatch() {
        ClassSession session = endedSession();
        when(sessions.findAllByStatus(SessionStatus.SCHEDULED)).thenReturn(List.of(session));
        when(rules.findByName(RuleNames.SESSION_AUTO_COMPLETE))
                .thenReturn(Optional.of(new UserRule(RuleNames.SESSION_AUTO_COMPLETE, "session.endsAt > now")));

        service().completeSessionsMatchingRule();

        assertEquals(SessionStatus.SCHEDULED, session.getStatus());
    }

    private ClassSession endedSession() {
        return new ClassSession("Yoga", new Trainer("Trainer", "trainer@example.test"),
                LocalDateTime.now().minusHours(2), 60, 8);
    }

    private AutomaticSessionCompletion service() {
        return new AutomaticSessionCompletion(sessions, new UserRuleService(rules));
    }
}
