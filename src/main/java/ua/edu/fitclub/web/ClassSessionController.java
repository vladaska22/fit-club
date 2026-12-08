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
import ua.edu.fitclub.domain.SessionStatus;
import ua.edu.fitclub.service.ClassSessionService;
import ua.edu.fitclub.service.EnrollmentService;
import ua.edu.fitclub.web.dto.ApiDtos.EnrollmentRequest;
import ua.edu.fitclub.web.dto.ApiDtos.EnrollmentResponse;
import ua.edu.fitclub.web.dto.ApiDtos.SessionRequest;
import ua.edu.fitclub.web.dto.ApiDtos.SessionResponse;
import ua.edu.fitclub.web.mapper.ApiMapper;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/sessions")
public class ClassSessionController {
    private final ClassSessionService service;
    private final EnrollmentService enrollmentService;
    private final ApiMapper mapper;

    public ClassSessionController(ClassSessionService service, EnrollmentService enrollmentService, ApiMapper mapper) {
        this.service = service;
        this.enrollmentService = enrollmentService;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<SessionResponse> create(@Valid @RequestBody SessionRequest r) {
        var saved = service.create(r.name(), r.trainerId(), r.startsAt(), r.durationMinutes(), r.capacity());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.session(saved));
    }

    @GetMapping("/{id}")
    public SessionResponse get(@PathVariable long id) {
        return mapper.session(service.get(id));
    }

    @GetMapping
    public List<SessionResponse> list(@RequestParam(required = false) Long trainerId,
                                      @RequestParam(required = false) LocalDate date, @RequestParam(required = false) SessionStatus status) {
        return service.list(trainerId, date, status).stream().map(mapper::session).toList();
    }

    @PutMapping("/{id}")
    public SessionResponse update(@PathVariable long id, @Valid @RequestBody SessionRequest r) {
        return mapper.session(service.update(id, r.name(), r.trainerId(), r.startsAt(), r.durationMinutes(), r.capacity()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/complete")
    public SessionResponse complete(@PathVariable long id) {
        return mapper.session(service.complete(id));
    }

    @PostMapping("/{id}/cancel")
    public SessionResponse cancel(@PathVariable long id) {
        return mapper.session(service.cancel(id));
    }

    @PostMapping("/{id}/enrollments")
    public ResponseEntity<EnrollmentResponse> enroll(@PathVariable long id, @Valid @RequestBody EnrollmentRequest r) {
        var saved = enrollmentService.enroll(id, r.memberId());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{memberId}").buildAndExpand(r.memberId()).toUri();
        return ResponseEntity.created(location).body(mapper.enrollment(saved));
    }

    @DeleteMapping("/{id}/enrollments/{memberId}")
    public ResponseEntity<Void> withdraw(@PathVariable long id, @PathVariable long memberId) {
        enrollmentService.withdraw(id, memberId);
        return ResponseEntity.noContent().build();
    }
}
