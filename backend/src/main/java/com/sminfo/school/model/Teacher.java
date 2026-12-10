package com.sminfo.school.model;

import jakarta.persistence.*;

@Entity
@Table(name = "teachers")
public class Teacher {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 140)
    private String fullName;

    @Column(nullable = false, length = 100)
    private String subject;

    @Column(length = 150)
    private String email;

    @Column(nullable = false)
    private boolean active = true;

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public void setFullName(String value) { fullName = value; }
    public String getSubject() { return subject; }
    public void setSubject(String value) { subject = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = value; }
    public boolean isActive() { return active; }
    public void setActive(boolean value) { active = value; }
}
