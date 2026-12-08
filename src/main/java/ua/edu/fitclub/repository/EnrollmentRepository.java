package ua.edu.fitclub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

import ua.edu.fitclub.domain.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findBySessionIdAndMemberId(Long sessionId, Long memberId);

    List<Enrollment> findAllBySessionId(Long sessionId);

    long deleteBySessionId(Long sessionId);
}
