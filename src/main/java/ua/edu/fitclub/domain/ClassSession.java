package ua.edu.fitclub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import ua.edu.fitclub.constant.ValidationLimits;

import java.time.LocalDateTime;

@Entity
@Table(name = "class_sessions")
public class ClassSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private long version;
    @Column(nullable = false, length = ValidationLimits.SESSION_NAME)
    private String name;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "trainer_id", nullable = false)
    private Trainer trainer;
    @Column(name = "starts_at", nullable = false)
    private LocalDateTime startsAt;
    @Column(name = "duration_minutes", nullable = false)
    private int durationMinutes;
    @Column(nullable = false)
    private int capacity;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = ValidationLimits.STATUS)
    private SessionStatus status = SessionStatus.SCHEDULED;

    protected ClassSession() {
    }

    public ClassSession(String name, Trainer trainer, LocalDateTime startsAt, int durationMinutes, int capacity) {
        this.name = name;
        this.trainer = trainer;
        this.startsAt = startsAt;
        this.durationMinutes = durationMinutes;
        this.capacity = capacity;
    }

    public void update(String name, Trainer trainer, LocalDateTime startsAt, int durationMinutes, int capacity) {
        if (status != SessionStatus.SCHEDULED) throw new IllegalStateException("Only scheduled sessions can be edited");
        this.name = name;
        this.trainer = trainer;
        this.startsAt = startsAt;
        this.durationMinutes = durationMinutes;
        this.capacity = capacity;
    }

    public void complete() {
        transition(SessionStatus.COMPLETED);
    }

    public void cancel() {
        transition(SessionStatus.CANCELLED);
    }

    private void transition(SessionStatus target) {
        if (status != SessionStatus.SCHEDULED)
            throw new IllegalStateException("Only scheduled sessions can change state");
        status = target;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public int getCapacity() {
        return capacity;
    }

    public SessionStatus getStatus() {
        return status;
    }
}
