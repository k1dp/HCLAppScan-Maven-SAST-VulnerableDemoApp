package com.example.vulnerableapp.model;

import javax.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username")
    private String username;

    // VULNERABILITY: Password stored in plain text (Sensitive Information Disclosure)
    @Column(name = "password")
    private String password;

    // VULNERABILITY: Credit card stored in plain text (Sensitive Information Disclosure)
    @Column(name = "credit_card")
    private String creditCard;

    @Column(name = "email")
    private String email;

    @Column(name = "role")
    private String role;

    // VULNERABILITY: SSN stored without encryption
    @Column(name = "ssn")
    private String ssn;

    public User() {}

    public User(String username, String password, String email, String role) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getCreditCard() { return creditCard; }
    public void setCreditCard(String creditCard) { this.creditCard = creditCard; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getSsn() { return ssn; }
    public void setSsn(String ssn) { this.ssn = ssn; }
}
