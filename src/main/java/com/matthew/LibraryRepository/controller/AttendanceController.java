package com.matthew.LibraryRepository.controller;

import com.matthew.LibraryRepository.DTO.AttendanceLogResponse;
import com.matthew.LibraryRepository.service.AttendanceService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping
    public List<AttendanceLogResponse> getAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return attendanceService.getAll(date);
    }

    @GetMapping("/inside")
    public List<AttendanceLogResponse> inside() {
        return attendanceService.getInsideNow();
    }

    @GetMapping("/student/{studentId}")
    public List<AttendanceLogResponse> byStudent(@PathVariable Long studentId) {
        return attendanceService.getByStudent(studentId);
    }
}