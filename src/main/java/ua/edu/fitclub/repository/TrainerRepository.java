package ua.edu.fitclub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.edu.fitclub.domain.Trainer;

import java.util.List;

public interface TrainerRepository extends JpaRepository<Trainer, Long> {
    List<Trainer> findAllByNameContainingIgnoreCase(String name);
}
