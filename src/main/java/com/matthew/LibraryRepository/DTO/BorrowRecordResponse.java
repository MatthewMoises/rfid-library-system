package com.matthew.LibraryRepository.DTO;

import java.time.LocalDate;

public record BorrowRecordResponse(
        Long id,
        String reservationCode,
        Long studentId,
        String studentName,
        String bookCode,
        String bookTitle,
        LocalDate borrowDate,
        LocalDate dueDate,
        LocalDate returnDate,
        String status) {}