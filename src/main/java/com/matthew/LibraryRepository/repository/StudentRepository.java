package com.matthew.LibraryRepository.repository;

import com.matthew.LibraryRepository.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByStudentNumber(String studentNumber);
    Optional<Student> findByRfidUid(String rfidUid);
    boolean existsByRfidUid(String rfidUid);
}
