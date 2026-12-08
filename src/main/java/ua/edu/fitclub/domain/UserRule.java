package ua.edu.fitclub.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ua.edu.fitclub.constant.ValidationLimits;

@Entity
@Table(name = "user_rules")
public class UserRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = ValidationLimits.RULE_NAME)
    private String name;
    @Column(nullable = false, length = ValidationLimits.RULE_EXPRESSION)
    private String expression;

    protected UserRule() {
    }

    public UserRule(String name, String expression) {
        this.name = name;
        this.expression = expression;
    }

    public void update(String expression) {
        this.expression = expression;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getExpression() {
        return expression;
    }
}
