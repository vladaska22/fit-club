package ua.edu.fitclub.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.fitclub.constant.BusinessLimits;
import ua.edu.fitclub.constant.RuleNames;
import ua.edu.fitclub.domain.ClassSession;
import ua.edu.fitclub.domain.SessionStatus;
import ua.edu.fitclub.repository.ClassSessionRepository;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class AutomaticSessionCompletion {
    private final ClassSessionRepository sessions;
    private final UserRuleService rules;

    public AutomaticSessionCompletion(ClassSessionRepository sessions, UserRuleService rules) {
        this.sessions = sessions;
        this.rules = rules;
    }

    @Scheduled(fixedDelay = BusinessLimits.SESSION_RULE_CHECK_INTERVAL_MS)
    @Transactional
    public void completeSessionsMatchingRule() {
        LocalDateTime now = LocalDateTime.now();
        for (ClassSession session : sessions.findAllByStatus(SessionStatus.SCHEDULED)) {
            LocalDateTime endsAt = session.getStartsAt().plusMinutes(session.getDurationMinutes());
            Map<String, Object> facts = Map.of(
                    "session", Map.of("name", session.getName(), "startsAt", session.getStartsAt(),
                            "endsAt", endsAt, "capacity", session.getCapacity()),
                    "now", now);
            if (rules.evaluateBoolean(RuleNames.SESSION_AUTO_COMPLETE, facts, false)) {
                session.complete();
            }
        }
    }
}
