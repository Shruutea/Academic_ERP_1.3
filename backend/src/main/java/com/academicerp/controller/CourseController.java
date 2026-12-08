package com.academicerp.controller;

import com.academicerp.dto.CourseResponse;
import com.academicerp.dto.SelectionRulesResponse;
import com.academicerp.service.CourseService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Readable by both ADMIN and STUDENT (see SecurityConfig).
@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseResponse> getAllCourses() {
        return courseService.getAllCourses();
    }

    @GetMapping("/rules")
    public SelectionRulesResponse getRules() {
        return courseService.getRules();
    }
}
