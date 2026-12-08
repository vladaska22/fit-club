package ua.edu.fitclub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.fitclub.domain.Member;

import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findAllByNameContainingIgnoreCase(String name);
}
