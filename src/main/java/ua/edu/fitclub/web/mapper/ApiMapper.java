package ua.edu.fitclub.web.mapper;

import org.springframework.stereotype.Component;
import ua.edu.fitclub.domain.ClassSession;
import ua.edu.fitclub.domain.Enrollment;
import ua.edu.fitclub.domain.Member;
import ua.edu.fitclub.domain.Trainer;
import ua.edu.fitclub.domain.UserRule;
import ua.edu.fitclub.web.dto.ApiDtos.EnrollmentResponse;
import ua.edu.fitclub.web.dto.ApiDtos.PersonResponse;
import ua.edu.fitclub.web.dto.ApiDtos.RuleResponse;
import ua.edu.fitclub.web.dto.ApiDtos.SessionResponse;

@Component
public class ApiMapper {
    public PersonResponse person(Trainer t) {
        return new PersonResponse(t.getId(), t.getName(), t.getEmail());
    }

    public PersonResponse person(Member m) {
        return new PersonResponse(m.getId(), m.getName(), m.getEmail());
    }

    public SessionResponse session(ClassSession s) {
        return new SessionResponse(s.getId(), s.getName(), s.getTrainer().getId(), s.getTrainer().getName(),
                s.getStartsAt(), s.getDurationMinutes(), s.getCapacity(), s.getStatus().name());
    }

    public EnrollmentResponse enrollment(Enrollment e) {
        return new EnrollmentResponse(e.getId(), e.getSession().getId(), e.getMember().getId(), e.getStatus().name());
    }

    public RuleResponse rule(UserRule r) {
        return new RuleResponse(r.getId(), r.getName(), r.getExpression());
    }
}
