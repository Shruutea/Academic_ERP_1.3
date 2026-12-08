package com.academicerp.dto;

import java.time.LocalDateTime;

// One student enrolled in a course (admin view).
public record EnrolledStudentResponse(
        Long id,
        String rollNumber,
        String name,
        String email,
        LocalDateTime selectedAt
) {
}
