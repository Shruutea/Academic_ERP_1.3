package com.academicerp.dto;

import java.util.List;

public record CourseResponse(
        Long id,
        String courseCode,
        String name,
        String description,
        Integer credits,
        Integer capacity,
        long enrolledCount,
        String facultyName,
        List<PrerequisiteDto> prerequisites
) {
}
