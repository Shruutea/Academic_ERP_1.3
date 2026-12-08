package com.academicerp.service;

import com.academicerp.config.SelectionRules;
import com.academicerp.dto.CourseResponse;
import com.academicerp.dto.CourseSelectionRequest;
import com.academicerp.dto.StudentProfileResponse;
import com.academicerp.entity.Course;
import com.academicerp.entity.Student;
import com.academicerp.entity.StudentCourse;
import com.academicerp.exception.BadRequestException;
import com.academicerp.exception.ResourceNotFoundException;
import com.academicerp.repository.CourseRepository;
import com.academicerp.repository.StudentCourseRepository;
import com.academicerp.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Use case 1.3: Student Course Selection
@Service
public class CourseSelectionService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentCourseRepository studentCourseRepository;
    private final CourseService courseService;
    private final SelectionRules selectionRules;

    public CourseSelectionService(StudentRepository studentRepository,
                                  CourseRepository courseRepository,
                                  StudentCourseRepository studentCourseRepository,
                                  CourseService courseService,
                                  SelectionRules selectionRules) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.studentCourseRepository = studentCourseRepository;
        this.courseService = courseService;
        this.selectionRules = selectionRules;
    }

    // The logged-in student's details + the courses they have already selected.
    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(String email) {
        Student student = findStudentByEmail(email);
        return buildProfile(student);
    }

    /*
     * Saves the student's complete selection (replaces any earlier selection).
     *
     * Rules checked (ALL errors are collected and returned together):
     *   1. Number of courses must be between min and max (4..6).
     *   2. No duplicate course ids.
     *   3. Every course id must exist.
     *   4. Prerequisite rule: a course can be selected only if each of its
     *      prerequisites is ALSO in the selection.
     *   5. Capacity: the course must still have a free seat
     *      (seats already taken by THIS student don't count against them).
     *
     * @Transactional -> the delete + inserts happen together, or not at all.
     */
    @Transactional
    public StudentProfileResponse saveSelection(String email, CourseSelectionRequest request) {
        Student student = findStudentByEmail(email);
        List<Long> courseIds = request.courseIds();

        // ---- Rule 2: duplicates ----
        Set<Long> uniqueIds = new HashSet<>(courseIds);
        if (uniqueIds.size() != courseIds.size()) {
            throw new BadRequestException("The same course was selected more than once");
        }

        // ---- Rule 1: count ----
        int min = selectionRules.getMinCourses();
        int max = selectionRules.getMaxCourses();
        if (!selectionRules.isValidCount(uniqueIds.size())) {
            throw new BadRequestException(
                    "You must select between " + min + " and " + max + " courses (you selected " + uniqueIds.size() + ")");
        }

        // ---- Rule 3: all courses exist ----
        List<Course> courses = courseRepository.findAllById(uniqueIds);
        if (courses.size() != uniqueIds.size()) {
            Set<Long> foundIds = new HashSet<>();
            for (Course c : courses) {
                foundIds.add(c.getId());
            }
            List<Long> missing = new ArrayList<>();
            for (Long id : uniqueIds) {
                if (!foundIds.contains(id)) {
                    missing.add(id);
                }
            }
            throw new ResourceNotFoundException("Course(s) not found: " + missing);
        }

        List<String> errors = new ArrayList<>();

        // ---- Rule 4: prerequisites ----
        for (Course course : courses) {
            for (Course prereq : course.getPrerequisites()) {
                if (!uniqueIds.contains(prereq.getId())) {
                    errors.add(course.getCourseCode() + " (" + course.getName() + ") requires "
                            + prereq.getCourseCode() + " (" + prereq.getName() + ") to be selected first");
                }
            }
        }

        // ---- Rule 5: capacity ----
        for (Course course : courses) {
            long takenByOthers = studentCourseRepository.countByCourse_IdAndStudent_IdNot(course.getId(), student.getId());
            if (takenByOthers >= course.getCapacity()) {
                errors.add(course.getCourseCode() + " (" + course.getName() + ") is full ("
                        + course.getCapacity() + "/" + course.getCapacity() + " seats taken)");
            }
        }

        if (!errors.isEmpty()) {
            throw new BadRequestException("Course selection is not valid", errors);
        }

        // ---- Save: remove old selection, insert new one ----
        studentCourseRepository.deleteAllByStudentId(student.getId());

        List<StudentCourse> rows = new ArrayList<>();
        for (Course course : courses) {
            rows.add(new StudentCourse(student, course));
        }
        studentCourseRepository.saveAll(rows);

        return buildProfile(student);
    }

    // ---------------- helpers ----------------

    private Student findStudentByEmail(String email) {
        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No student found for " + email));
    }

    // Also used by AdminService to show one student's selection.
    public StudentProfileResponse buildProfile(Student student) {
        List<StudentCourse> selections = studentCourseRepository.findByStudent_Id(student.getId());

        List<CourseResponse> selected = new ArrayList<>();
        int totalCredits = 0;
        for (StudentCourse sc : selections) {
            selected.add(courseService.toResponse(sc.getCourse()));
            totalCredits += sc.getCourse().getCredits();
        }
        selected.sort(Comparator.comparing(CourseResponse::courseCode));

        return new StudentProfileResponse(
                student.getId(),
                student.getRollNumber(),
                student.getFullName(),
                student.getEmail(),
                totalCredits,
                selected
        );
    }
}
