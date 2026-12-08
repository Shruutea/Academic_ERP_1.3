package com.academicerp.repository;

import com.academicerp.entity.Course;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    // @EntityGraph loads faculty and prerequisites in the same query (avoids N+1 queries).
    @EntityGraph(attributePaths = {"faculty", "prerequisites"})
    List<Course> findAllByOrderByCourseCodeAsc();
}
