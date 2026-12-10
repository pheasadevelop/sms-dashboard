package com.sminfo.school.repository;

import com.sminfo.school.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    long countByStatus(Student.Status status);
    List<Student> findTop5ByOrderByCreatedAtDesc();
    boolean existsByStudentCode(String studentCode);
}
