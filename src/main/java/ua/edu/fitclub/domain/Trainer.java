package ua.edu.fitclub.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "trainers")
public class Trainer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, unique = true, length = 254)
    private String email;

    protected Trainer() {}
    public Trainer(String name, String email) { this.name = name; this.email = email; }
    public void update(String name, String email) { this.name = name; this.email = email; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
}
