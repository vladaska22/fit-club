package ua.edu.fitclub.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

import ua.edu.fitclub.domain.UserRule;

public interface UserRuleRepository extends JpaRepository<UserRule, Long> {
    Optional<UserRule> findByName(String name);

    List<UserRule> findAllByNameContainingIgnoreCase(String name);
}
