package com.academicerp.controller;

import com.academicerp.dto.EnrolledStudentResponse;
import com.academicerp.dto.StudentProfileResponse;
import com.academicerp.dto.StudentSummaryResponse;
import com.academicerp.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Only ROLE_ADMIN can reach these (see SecurityConfig).
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/students")
    public List<StudentSummaryResponse> getAllStudents() {
        return adminService.getAllStudents();
    }

    @GetMapping("/students/{studentId}/courses")
    public StudentProfileResponse getStudentSelection(@PathVariable("studentId") Long studentId) {
        return adminService.getStudentSelection(studentId);
    }

    @DeleteMapping("/students/{studentId}/courses")
    public ResponseEntity<Void> resetStudentSelection(@PathVariable("studentId") Long studentId) {
        adminService.resetStudentSelection(studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/courses/{courseId}/students")
    public List<EnrolledStudentResponse> getStudentsInCourse(@PathVariable("courseId") Long courseId) {
        return adminService.getStudentsInCourse(courseId);
    }
}
