package com.sminfo.school.dto;

import com.sminfo.school.model.Student;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record StudentRequest(
    @NotBlank @Size(max = 30) String studentCode,
    @NotBlank @Size(max = 80) String firstName,
    @NotBlank @Size(max = 80) String lastName,
    @NotNull Student.Gender gender,
    @Email @Size(max = 150) String email,
    @NotBlank @Size(max = 60) String className,
    @NotNull Student.Status status,
    LocalDate dateOfBirth
) {}
