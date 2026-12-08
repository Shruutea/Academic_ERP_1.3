package com.academicerp.controller;

import com.academicerp.dto.CourseSelectionRequest;
import com.academicerp.dto.StudentProfileResponse;
import com.academicerp.service.CourseSelectionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

// Only ROLE_STUDENT can reach these (see SecurityConfig).
// The student is identified from the JWT (authentication.getName() = email),
// never from the request body - so one student cannot change another's selection.
@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final CourseSelectionService courseSelectionService;

    public StudentController(CourseSelectionService courseSelectionService) {
        this.courseSelectionService = courseSelectionService;
    }

    @GetMapping("/me")
    public StudentProfileResponse getMyProfile(Authentication authentication) {
        return courseSelectionService.getProfile(authentication.getName());
    }

    @PutMapping("/courses")
    public StudentProfileResponse saveMyCourses(Authentication authentication,
                                                @Valid @RequestBody CourseSelectionRequest request) {
        return courseSelectionService.saveSelection(authentication.getName(), request);
    }
}
