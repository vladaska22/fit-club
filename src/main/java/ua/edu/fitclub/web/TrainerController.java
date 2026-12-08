package ua.edu.fitclub.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ua.edu.fitclub.service.TrainerService;
import ua.edu.fitclub.web.dto.ApiDtos.PersonRequest;
import ua.edu.fitclub.web.dto.ApiDtos.PersonResponse;
import ua.edu.fitclub.web.mapper.ApiMapper;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/trainers")
public class TrainerController {
    private final TrainerService service;
    private final ApiMapper mapper;

    public TrainerController(TrainerService service, ApiMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<PersonResponse> create(@Valid @RequestBody PersonRequest r) {
        var saved = service.create(r.name(), r.email());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.person(saved));
    }

    @GetMapping("/{id}")
    public PersonResponse get(@PathVariable long id) {
        return mapper.person(service.get(id));
    }

    @GetMapping
    public List<PersonResponse> list(@RequestParam(required = false) String name) {
        return service.list(name).stream().map(mapper::person).toList();
    }

    @PutMapping("/{id}")
    public PersonResponse update(@PathVariable long id, @Valid @RequestBody PersonRequest r) {
        return mapper.person(service.update(id, r.name(), r.email()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
