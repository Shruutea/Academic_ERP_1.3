package com.academicerp.dto;

import java.util.List;

public record StudentProfileResponse(
        Long id,
        String rollNumber,
        String name,
        String email,
        int totalCredits,
        List<CourseResponse> selectedCourses
) {
}
