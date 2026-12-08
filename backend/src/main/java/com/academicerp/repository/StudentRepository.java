package com.academicerp.repository;

import com.academicerp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    // SELECT * FROM student WHERE email = ?
    Optional<Student> findByEmail(String email);

    List<Student> findAllByOrderByRollNumberAsc();
}
