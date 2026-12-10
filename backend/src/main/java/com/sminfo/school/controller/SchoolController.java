package com.sminfo.school.controller;

import com.sminfo.school.dto.StudentRequest;
import com.sminfo.school.model.*;
import com.sminfo.school.service.SchoolService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class SchoolController {
    private final SchoolService service;

    public SchoolController(SchoolService service) { this.service = service; }

    @GetMapping("/dashboard/summary")
    public Map<String, Object> summary() { return service.dashboardSummary(); }

    @GetMapping("/students")
    public List<Student> students() { return service.allStudents(); }

    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    public Student createStudent(@Valid @RequestBody StudentRequest request) {
        return service.createStudent(request);
    }

    @PutMapping("/students/{id}")
    public Student updateStudent(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        return service.updateStudent(id, request);
    }

    @DeleteMapping("/students/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id) { service.deleteStudent(id); }

    @GetMapping("/teachers")
    public List<Teacher> teachers() { return service.allTeachers(); }

    @GetMapping("/courses")
    public List<Course> courses() { return service.allCourses(); }

    @GetMapping("/dashboard/management")
    public Map<String, Object> management() {
        return Map.of(
            "labels", List.of("Week1", "Week2", "Week3", "Week4", "Week5", "Week6"),
            "present", List.of(48, 45, 72, 56, 44, 65),
            "absent", List.of(58, 34, 43, 61, 48, 52),
            "earning", List.of(24, 51, 42, 65, 51, 32)
        );
    }

    @GetMapping("/dashboard/subject-tasks")
    public List<Map<String, Object>> subjectTasks() {
        return List.of(
            Map.of("subject", "Mathematics", "score", 80),
            Map.of("subject", "English", "score", 94),
            Map.of("subject", "Physics", "score", 75),
            Map.of("subject", "English 02", "score", 62),
            Map.of("subject", "Islam", "score", 96)
        );
    }
}
