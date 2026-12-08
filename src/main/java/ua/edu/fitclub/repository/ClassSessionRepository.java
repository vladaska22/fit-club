package ua.edu.fitclub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.LockModeType;
import ua.edu.fitclub.domain.ClassSession;
import ua.edu.fitclub.domain.SessionStatus;

import java.time.LocalDateTime;
import java.util.List;

public interface ClassSessionRepository extends JpaRepository<ClassSession, Long>, JpaSpecificationExecutor<ClassSession> {
    @EntityGraph(attributePaths = "trainer")
    List<ClassSession> findAll(Specification<ClassSession> specification);

    @EntityGraph(attributePaths = "trainer")
    @Query("select s from ClassSession s where s.id = :id")
    java.util.Optional<ClassSession> findDetailedById(@Param("id") Long id);

    @Query("""
            select count(e) from Enrollment e where e.session.id = :sessionId and e.status = ua.edu.fitclub.domain.EnrollmentStatus.ACTIVE
            """)
    long countActive(@Param("sessionId") Long sessionId);

    @Query("""
            select count(e) > 0 from Enrollment e where e.session.id = :sessionId and e.member.id = :memberId
            """)
    boolean enrollmentExists(@Param("sessionId") Long sessionId, @Param("memberId") Long memberId);

    List<ClassSession> findAllByTrainerIdAndStatusAndIdNot(Long trainerId, SessionStatus status, Long id);

    List<ClassSession> findAllByTrainerIdAndStatus(Long trainerId, SessionStatus status);

    List<ClassSession> findAllByStatus(SessionStatus status);

    @Lock(LockModeType.OPTIMISTIC_FORCE_INCREMENT)
    @Query("select s from ClassSession s where s.id = :id")
    java.util.Optional<ClassSession> lockForEnrollment(@Param("id") Long id);
}
