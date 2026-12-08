package ua.edu.fitclub.service;

import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.context.expression.MapAccessor;
import org.springframework.expression.spel.SpelEvaluationException;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.SimpleEvaluationContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import ua.edu.fitclub.constant.BusinessLimits;
import ua.edu.fitclub.domain.UserRule;
import ua.edu.fitclub.repository.UserRuleRepository;

import java.util.Map;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserRuleService {
    private final UserRuleRepository repository;
    private final ExpressionParser parser = new SpelExpressionParser();
    private final SimpleEvaluationContext context = SimpleEvaluationContext
            .forPropertyAccessors(new MapAccessor(false)).withAssignmentDisabled().build();
    private final Cache<String, Expression> expressions = Caffeine.newBuilder()
            .maximumSize(BusinessLimits.EXPRESSION_CACHE_SIZE).build();

    public UserRuleService(UserRuleRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public UserRule create(String name, String expression) {
        validate(expression);
        return repository.save(new UserRule(name, expression));
    }

    @Transactional
    public UserRule update(long id, String expression) {
        validate(expression);
        UserRule rule = repository.findById(id).orElseThrow(() -> new NotFoundException("Rule", id));
        rule.update(expression);
        return rule;
    }

    public UserRule get(long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Rule", id));
    }

    public List<UserRule> list(String name) {
        return name == null || name.isBlank() ? repository.findAll() : repository.findAllByNameContainingIgnoreCase(name);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(get(id));
    }

    public Object evaluate(String name, Map<String, Object> facts) {
        UserRule rule = repository.findByName(name).orElseThrow(() -> new NotFoundException("Rule", name));
        Expression expression = expressions.get(rule.getExpression(), parser::parseExpression);
        try {
            return expression.getValue(context, facts);
        } catch (SpelEvaluationException e) {
            throw new IllegalArgumentException("Rule cannot be evaluated against supplied facts");
        }
    }

    public boolean evaluateIfPresent(String name, Map<String, Object> facts) {
        return evaluateBoolean(name, facts, true);
    }

    @Transactional(readOnly = true)
    public boolean evaluateBoolean(String name, Map<String, Object> facts, boolean defaultValue) {
        return repository.findByName(name).map(rule -> {
            Expression expression = expressions.get(rule.getExpression(), parser::parseExpression);
            Object result;
            try {
                result = expression.getValue(context, facts);
            } catch (SpelEvaluationException e) {
                throw new IllegalArgumentException("Rule cannot be evaluated against supplied facts");
            }
            if (!(result instanceof Boolean allowed))
                throw new IllegalStateException("Enrollment rule must return boolean");
            return allowed;
        }).orElse(defaultValue);
    }

    private void validate(String expression) {
        if (expression == null || expression.isBlank())
            throw new IllegalArgumentException("Expression must not be blank");
        try {
            parser.parseExpression(expression);
        } catch (org.springframework.expression.ParseException e) {
            throw new IllegalArgumentException("Invalid SpEL expression");
        }
    }
}
