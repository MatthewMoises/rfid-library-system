package com.matthew.LibraryRepository.repository;

import com.matthew.LibraryRepository.entity.BorrowRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    List<BorrowRecord> findAllByOrderByBorrowDateDescIdDesc();


    List<BorrowRecord> findByStudentIdOrderByBorrowDateDescIdDesc(Long studentId);
    boolean existsByStudentIdAndBookIdAndStatus(Long studentId, Long bookId, BorrowRecord.Status status);
}
