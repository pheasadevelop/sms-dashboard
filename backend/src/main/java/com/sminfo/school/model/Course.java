package com.sminfo.school.model;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String courseCode;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 80)
    private String gradeLevel;

    public Long getId() { return id; }
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String value) { courseCode = value; }
    public String getName() { return name; }
    public void setName(String value) { name = value; }
    public String getGradeLevel() { return gradeLevel; }
    public void setGradeLevel(String value) { gradeLevel = value; }
}
