package com.sminfo.school.service;

import com.sminfo.school.model.*;
import com.sminfo.school.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DemoDataLoader {
    @Bean
    CommandLineRunner loadDemoData(StudentRepository students, TeacherRepository teachers, CourseRepository courses) {
        return args -> {
            if (students.count() == 0) {
                addStudent(students, "STU-1001", "Lucas", "Jones", Student.Gender.MALE, "Grade 6");
                addStudent(students, "STU-1002", "Maya", "Smith", Student.Gender.FEMALE, "Grade 6");
                addStudent(students, "STU-1003", "Dara", "Sok", Student.Gender.MALE, "Grade 5");
                addStudent(students, "STU-1004", "Sofia", "Brown", Student.Gender.FEMALE, "Grade 4");
                addStudent(students, "STU-1005", "Lina", "Chen", Student.Gender.FEMALE, "Grade 6");
            }
            if (teachers.count() == 0) {
                addTeacher(teachers, "Mr. James", "Mathematics");
                addTeacher(teachers, "Mrs. Sophia", "English");
                addTeacher(teachers, "Mr. Robert", "Physics");
            }
            if (courses.count() == 0) {
                addCourse(courses, "MATH-01", "Mathematics", "Grade 6");
                addCourse(courses, "ENG-01", "English", "Grade 6");
                addCourse(courses, "PHY-01", "Physics", "Grade 6");
            }
        };
    }

    private void addStudent(StudentRepository repo, String code, String first, String last, Student.Gender gender, String grade) {
        Student s = new Student();
        s.setStudentCode(code); s.setFirstName(first); s.setLastName(last);
        s.setGender(gender); s.setClassName(grade); s.setStatus(Student.Status.ACTIVE);
        repo.save(s);
    }
    private void addTeacher(TeacherRepository repo, String name, String subject) {
        Teacher t = new Teacher(); t.setFullName(name); t.setSubject(subject); repo.save(t);
    }
    private void addCourse(CourseRepository repo, String code, String name, String grade) {
        Course c = new Course(); c.setCourseCode(code); c.setName(name); c.setGradeLevel(grade); repo.save(c);
    }
}
