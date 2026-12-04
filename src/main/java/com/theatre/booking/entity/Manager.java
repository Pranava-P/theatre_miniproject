package com.theatre.booking.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Managers")
public class Manager {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ManagerID")
    private Integer managerId;
    @Column(name = "Email", nullable = false, unique = true, length = 150)
    private String email;
    @Column(name = "PasswordHash", nullable = false, length = 100)
    private String passwordHash;

    public Manager() {}
    public Manager(String email, String passwordHash) { this.email = email; this.passwordHash = passwordHash; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
