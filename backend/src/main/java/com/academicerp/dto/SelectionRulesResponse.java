package com.academicerp.dto;

// Sent to the frontend so the UI uses the same min/max as the backend.
public record SelectionRulesResponse(
        int minCourses,
        int maxCourses
) {
}
