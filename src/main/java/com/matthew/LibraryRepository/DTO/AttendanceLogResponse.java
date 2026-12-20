package com.matthew.LibraryRepository.DTO;

import java.time.LocalDateTime;

public record AttendanceLogResponse(
        Long id,
        Long studentId,
        String studentName,
        String studentNumber,
        LocalDateTime timeIn,
        LocalDateTime timeOut,
        String status) {}