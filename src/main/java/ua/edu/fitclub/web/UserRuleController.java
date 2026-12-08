package ua.edu.fitclub.web;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import ua.edu.fitclub.service.UserRuleService;
import ua.edu.fitclub.web.dto.ApiDtos.*;
import ua.edu.fitclub.web.mapper.ApiMapper;
import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rules")
public class UserRuleController {
    private final UserRuleService service;
    private final ApiMapper mapper;
    public UserRuleController(UserRuleService service, ApiMapper mapper) { this.service = service; this.mapper = mapper; }
    @PostMapping public ResponseEntity<RuleResponse> create(@Valid @RequestBody RuleRequest r) {
        var saved = service.create(r.name(), r.expression());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(mapper.rule(saved));
    }
    @GetMapping("/{id}") public RuleResponse get(@PathVariable long id) { return mapper.rule(service.get(id)); }
    @GetMapping public List<RuleResponse> list(@RequestParam(required = false) String name) {
        return service.list(name).stream().map(mapper::rule).toList();
    }
    @PutMapping("/{id}") public RuleResponse update(@PathVariable long id, @Valid @RequestBody RuleUpdateRequest r) {
        return mapper.rule(service.update(id, r.expression()));
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id); return ResponseEntity.noContent().build();
    }
    @PostMapping("/{name}/evaluate") public EvaluationResponse evaluate(@PathVariable String name, @Valid @RequestBody EvaluationRequest r) {
        return new EvaluationResponse(service.evaluate(name, r.facts()));
    }
}
