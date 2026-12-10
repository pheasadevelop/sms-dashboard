package com.sminfo.school.service;

import com.sminfo.school.dto.StudentRequest;
import com.sminfo.school.model.*;
import com.sminfo.school.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class SchoolService {
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final CourseRepository courses;

    public SchoolService(StudentRepository students, TeacherRepository teachers, CourseRepository courses) {
        this.students = students;
        this.teachers = teachers;
        this.courses = courses;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboardSummary() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("students", students.count());
        result.put("activeStudents", students.countByStatus(Student.Status.ACTIVE));
        result.put("teachers", teachers.countByActiveTrue());
        result.put("privateTeachers", 0);
        result.put("courses", courses.count());
        result.put("totalRevenue", 62532);
        result.put("recentStudents", students.findTop5ByOrderByCreatedAtDesc());
        return result;
    }

    @Transactional(readOnly = true)
    public List<Student> allStudents() { return students.findAll(); }

    public Student createStudent(StudentRequest request) {
        if (students.existsByStudentCode(request.studentCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student code already exists");
        }
        Student student = new Student();
        apply(student, request);
        return students.save(student);
    }

    public Student updateStudent(Long id, StudentRequest request) {
        Student student = students.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        if (!student.getStudentCode().equals(request.studentCode()) &&
            students.existsByStudentCode(request.studentCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student code already exists");
        }
        apply(student, request);
        return students.save(student);
    }

    public void deleteStudent(Long id) {
        if (!students.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        students.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Teacher> allTeachers() { return teachers.findAll(); }

    @Transactional(readOnly = true)
    public List<Course> allCourses() { return courses.findAll(); }

    private void apply(Student s, StudentRequest r) {
        s.setStudentCode(r.studentCode());
        s.setFirstName(r.firstName());
        s.setLastName(r.lastName());
        s.setGender(r.gender());
        s.setEmail(r.email());
        s.setClassName(r.className());
        s.setStatus(r.status());
        s.setDateOfBirth(r.dateOfBirth());
    }
}
