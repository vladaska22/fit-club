package ua.edu.fitclub.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.fitclub.domain.ClassSession;
import ua.edu.fitclub.domain.Enrollment;
import ua.edu.fitclub.domain.EnrollmentStatus;
import ua.edu.fitclub.domain.SessionStatus;
import ua.edu.fitclub.domain.Trainer;
import ua.edu.fitclub.repository.ClassSessionRepository;
import ua.edu.fitclub.repository.EnrollmentRepository;
import ua.edu.fitclub.repository.TrainerRepository;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClassSessionService {
    private final ClassSessionRepository sessions;
    private final TrainerRepository trainers;
    private final EnrollmentRepository enrollments;

    public ClassSessionService(ClassSessionRepository sessions, TrainerRepository trainers, EnrollmentRepository enrollments) {
        this.sessions = sessions;
        this.trainers = trainers;
        this.enrollments = enrollments;
    }

    @Transactional
    public ClassSession create(String name, long trainerId, LocalDateTime startsAt, int duration, int capacity) {
        Trainer trainer = trainers.findById(trainerId).orElseThrow(() -> new NotFoundException("Trainer", trainerId));
        validateTimeAndCapacity(startsAt, duration, capacity);
        ensureNoOverlap(trainerId, null, startsAt, duration);
        return sessions.save(new ClassSession(name, trainer, startsAt, duration, capacity));
    }

    public ClassSession get(long id) {
        return sessions.findDetailedById(id).orElseThrow(() -> new NotFoundException("Session", id));
    }

    public List<ClassSession> list(Long trainerId, LocalDate date, SessionStatus status) {
        LocalDateTime from = date == null ? null : date.atStartOfDay();
        LocalDateTime to = from == null ? null : from.plusDays(1);
        Specification<ClassSession> filters = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (trainerId != null) predicates.add(builder.equal(root.get("trainer").get("id"), trainerId));
            if (status != null) predicates.add(builder.equal(root.get("status"), status));
            if (from != null) predicates.add(builder.greaterThanOrEqualTo(root.get("startsAt"), from));
            if (to != null) predicates.add(builder.lessThan(root.get("startsAt"), to));
            query.orderBy(builder.asc(root.get("startsAt")));
            return builder.and(predicates.toArray(Predicate[]::new));
        };
        return sessions.findAll(filters);
    }

    @Transactional
    public ClassSession update(long id, String name, long trainerId, LocalDateTime startsAt, int duration, int capacity) {
        ClassSession session = get(id);
        Trainer trainer = trainers.findById(trainerId).orElseThrow(() -> new NotFoundException("Trainer", trainerId));
        validateTimeAndCapacity(startsAt, duration, capacity);
        if (sessions.countActive(id) > capacity)
            throw new IllegalStateException("Capacity is below current enrollment");
        ensureNoOverlap(trainerId, id, startsAt, duration);
        session.update(name, trainer, startsAt, duration, capacity);
        return session;
    }

    @Transactional
    public void delete(long id) {
        sessions.delete(get(id));
    }

    @Transactional
    public ClassSession complete(long id) {
        ClassSession s = get(id);
        s.complete();
        return s;
    }

    @Transactional
    public ClassSession cancel(long id) {
        ClassSession s = get(id);
        s.cancel();
        enrollments.findAllBySessionId(id).stream().filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE).forEach(Enrollment::cancel);
        return s;
    }

    private void validateTimeAndCapacity(LocalDateTime startsAt, int duration, int capacity) {
        if (!startsAt.isAfter(LocalDateTime.now()))
            throw new IllegalArgumentException("Session must start in the future");
        if (duration < 1 || capacity < 1) throw new IllegalArgumentException("Duration and capacity must be positive");
    }

    private void ensureNoOverlap(long trainerId, Long excludeId, LocalDateTime start, int duration) {
        LocalDateTime end = start.plusMinutes(duration);
        List<ClassSession> scheduled = excludeId == null
                ? sessions.findAllByTrainerIdAndStatus(trainerId, SessionStatus.SCHEDULED)
                : sessions.findAllByTrainerIdAndStatusAndIdNot(trainerId, SessionStatus.SCHEDULED, excludeId);
        boolean overlaps = scheduled
                .stream().anyMatch(s -> start.isBefore(s.getStartsAt().plusMinutes(s.getDurationMinutes()))
                        && s.getStartsAt().isBefore(end));
        if (overlaps) throw new IllegalStateException("Trainer already has an overlapping session");
    }
}
