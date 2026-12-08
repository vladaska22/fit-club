package ua.edu.fitclub.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "user_rules")
public class UserRule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 80)
    private String name;
    @Column(nullable = false, length = 1000)
    private String expression;

    protected UserRule() {}
    public UserRule(String name, String expression) { this.name = name; this.expression = expression; }
    public void update(String expression) { this.expression = expression; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getExpression() { return expression; }
}
