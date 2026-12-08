package com.academicerp.repository;

import com.academicerp.entity.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentCourseRepository extends JpaRepository<StudentCourse, Long> {

    // All courses selected by one student
    List<StudentCourse> findByStudent_Id(Long studentId);

    // All students who selected one course
    List<StudentCourse> findByCourse_Id(Long courseId);

    // How many students selected this course
    long countByCourse_Id(Long courseId);

    // How many OTHER students selected this course (used for the capacity check)
    long countByCourse_IdAndStudent_IdNot(Long courseId, Long studentId);

    long countByStudent_Id(Long studentId);

    // Runs the DELETE immediately, so the new rows can be inserted right after
    // without hitting the UNIQUE(student_id, course_id) constraint.
    @Modifying(flushAutomatically = true)
    @Query("DELETE FROM StudentCourse sc WHERE sc.student.id = :studentId")
    int deleteAllByStudentId(@Param("studentId") Long studentId);
}
