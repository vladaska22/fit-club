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
import jakarta.persistence.UniqueConstraint;
import ua.edu.fitclub.constant.ValidationLimits;

@Entity
@Table(name = "enrollments", uniqueConstraints = @UniqueConstraint(columnNames = {"session_id", "member_id"}))
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private ClassSession session;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = ValidationLimits.STATUS)
    private EnrollmentStatus status = EnrollmentStatus.ACTIVE;

    protected Enrollment() {
    }

    public Enrollment(ClassSession session, Member member) {
        this.session = session;
        this.member = member;
    }

    public Long getId() {
        return id;
    }

    public ClassSession getSession() {
        return session;
    }

    public Member getMember() {
        return member;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void cancel() {
        status = EnrollmentStatus.CANCELLED;
    }
}
