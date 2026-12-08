package com.academicerp.service;

import com.academicerp.config.SelectionRules;
import com.academicerp.dto.EnrolledStudentResponse;
import com.academicerp.dto.StudentProfileResponse;
import com.academicerp.dto.StudentSummaryResponse;
import com.academicerp.entity.Student;
import com.academicerp.entity.StudentCourse;
import com.academicerp.exception.ResourceNotFoundException;
import com.academicerp.repository.CourseRepository;
import com.academicerp.repository.StudentCourseRepository;
import com.academicerp.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// Admin side of 1.3: monitor who selected what, and reset a student's selection.
@Service
public class AdminService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final CourseSelectionService courseSelectionService;
    private final SelectionRules selectionRules;

    public AdminService(StudentRepository studentRepository,
                        CourseRepository courseRepository,
                        StudentCourseRepository studentCourseRepository,
                        CourseSelectionService courseSelectionService,
                        SelectionRules selectionRules) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.studentCourseRepository = studentCourseRepository;
        this.courseSelectionService = courseSelectionService;
        this.selectionRules = selectionRules;
    }

    @Transactional(readOnly = true)
    public List<StudentSummaryResponse> getAllStudents() {
        List<StudentSummaryResponse> result = new ArrayList<>();
        for (Student s : studentRepository.findAllByOrderByRollNumberAsc()) {
            long count = studentCourseRepository.countByStudent_Id(s.getId());
            String status = selectionRules.isValidCount(count) ? "COMPLETE" : "INCOMPLETE";
            result.add(new StudentSummaryResponse(s.getId(), s.getRollNumber(), s.getFullName(), s.getEmail(), count, status));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getStudentSelection(Long studentId) {
        Student student = findStudent(studentId);
        return courseSelectionService.buildProfile(student);
    }

    @Transactional(readOnly = true)
    public List<EnrolledStudentResponse> getStudentsInCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new ResourceNotFoundException("Course not found with id " + courseId);
        }
        List<EnrolledStudentResponse> result = new ArrayList<>();
        for (StudentCourse sc : studentCourseRepository.findByCourse_Id(courseId)) {
            Student s = sc.getStudent();
            result.add(new EnrolledStudentResponse(s.getId(), s.getRollNumber(), s.getFullName(), s.getEmail(), sc.getSelectedAt()));
        }
        result.sort(Comparator.comparing(EnrolledStudentResponse::rollNumber));
        return result;
    }

    // Clears a student's selection so they can choose again.
    @Transactional
    public void resetStudentSelection(Long studentId) {
        Student student = findStudent(studentId);
        studentCourseRepository.deleteAllByStudentId(student.getId());
    }

    private Student findStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + studentId));
    }
}
