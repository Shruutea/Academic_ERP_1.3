package com.academicerp.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

// Body of PUT /api/student/courses  ->  { "courseIds": [1, 2, 3, 4] }
// The min/max count is checked in CourseSelectionService (values come from application.properties).
public record CourseSelectionRequest(
        @NotNull(message = "courseIds is required")
        List<@NotNull(message = "courseIds must not contain null") Long> courseIds
) {
}
