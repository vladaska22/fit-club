package ua.edu.fitclub.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.fitclub.domain.Trainer;
import ua.edu.fitclub.repository.TrainerRepository;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TrainerService {
    private final TrainerRepository repository;

    public TrainerService(TrainerRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Trainer create(String name, String email) {
        return repository.save(new Trainer(name, email));
    }

    public Trainer get(long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Trainer", id));
    }

    public List<Trainer> list(String name) {
        return name == null || name.isBlank() ? repository.findAll() : repository.findAllByNameContainingIgnoreCase(name);
    }

    @Transactional
    public Trainer update(long id, String name, String email) {
        Trainer t = get(id);
        t.update(name, email);
        return t;
    }

    @Transactional
    public void delete(long id) {
        repository.delete(get(id));
    }
}
