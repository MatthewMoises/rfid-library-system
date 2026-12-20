package com.matthew.LibraryRepository.DTO;


import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        String reservationCode,
        String status,
        LocalDateTime reservedAt,
        String studentName,
        String bookCode,
        String bookTitle) {}