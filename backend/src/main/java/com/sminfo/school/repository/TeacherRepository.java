package com.sminfo.school.repository;

import com.sminfo.school.model.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    long countByActiveTrue();
}
