package ua.edu.fitclub.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.fitclub.constant.BusinessLimits;
import ua.edu.fitclub.domain.*;
import ua.edu.fitclub.repository.*;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@Transactional
public class EnrollmentService {
    private final ClassSessionRepository sessions;
    private final MemberRepository members;
    private final EnrollmentRepository enrollments;
    private final UserRuleService rules;

    public EnrollmentService(ClassSessionRepository sessions, MemberRepository members, EnrollmentRepository enrollments, UserRuleService rules) {
        this.sessions = sessions; this.members = members; this.enrollments = enrollments; this.rules = rules;
    }
    public Enrollment enroll(long sessionId, long memberId) {
        ClassSession session = sessions.lockForEnrollment(sessionId).orElseThrow(() -> new NotFoundException("Session", sessionId));
        Member member = members.findById(memberId).orElseThrow(() -> new NotFoundException("Member", memberId));
        checkEnrollmentWindow(session);
        if (session.getStatus() != SessionStatus.SCHEDULED) throw new IllegalStateException("Session is not scheduled");
        if (enrollments.findBySessionIdAndMemberId(sessionId, memberId).isPresent()) throw new IllegalStateException("Member is already enrolled");
        if (sessions.countActive(sessionId) >= session.getCapacity()) throw new IllegalStateException("Session is full");
        if (!rules.evaluateIfPresent("enrollment.allowed", Map.of("session", Map.of("capacity", session.getCapacity()),
                "member", Map.of("id", memberId)))) throw new IllegalStateException("Enrollment denied by rule");
        return enrollments.save(new Enrollment(session, member));
    }
    public void withdraw(long sessionId, long memberId) {
        ClassSession session = sessions.findById(sessionId).orElseThrow(() -> new NotFoundException("Session", sessionId));
        checkEnrollmentWindow(session);
        if (session.getStatus() != SessionStatus.SCHEDULED) throw new IllegalStateException("Session is not scheduled");
        Enrollment enrollment = enrollments.findBySessionIdAndMemberId(sessionId, memberId)
                .orElseThrow(() -> new NotFoundException("Enrollment", memberId));
        enrollments.delete(enrollment);
    }
    private void checkEnrollmentWindow(ClassSession session) {
        if (LocalDateTime.now().isAfter(session.getStartsAt().minus(BusinessLimits.ENROLLMENT_CUTOFF)))
            throw new IllegalStateException("Enrollment changes close two hours before the session");
    }
}
