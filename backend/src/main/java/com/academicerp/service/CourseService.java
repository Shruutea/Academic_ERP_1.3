package com.academicerp.service;

import com.academicerp.config.SelectionRules;
import com.academicerp.dto.CourseResponse;
import com.academicerp.dto.PrerequisiteDto;
import com.academicerp.dto.SelectionRulesResponse;
import com.academicerp.entity.Course;
import com.academicerp.repository.CourseRepository;
import com.academicerp.repository.StudentCourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final SelectionRules selectionRules;

    public CourseService(CourseRepository courseRepository,
                         StudentCourseRepository studentCourseRepository,
                         SelectionRules selectionRules) {
        this.courseRepository = courseRepository;
        this.studentCourseRepository = studentCourseRepository;
        this.selectionRules = selectionRules;
    }

    // List of all courses with professor, prerequisites and seats filled.
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAllByOrderByCourseCodeAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    public SelectionRulesResponse getRules() {
        return new SelectionRulesResponse(selectionRules.getMinCourses(), selectionRules.getMaxCourses());
    }

    // Entity -> DTO. Must be called inside a transaction (faculty/prerequisites are LAZY).
    public CourseResponse toResponse(Course course) {
        List<PrerequisiteDto> prereqs = course.getPrerequisites().stream()
                .sorted(Comparator.comparing(Course::getCourseCode))
                .map(p -> new PrerequisiteDto(p.getId(), p.getCourseCode(), p.getName()))
                .toList();

        String facultyName = course.getFaculty() == null ? "TBA" : course.getFaculty().getFullName();

        return new CourseResponse(
                course.getId(),
                course.getCourseCode(),
                course.getName(),
                course.getDescription(),
                course.getCredits(),
                course.getCapacity(),
                studentCourseRepository.countByCourse_Id(course.getId()),
                facultyName,
                prereqs
        );
    }
}
