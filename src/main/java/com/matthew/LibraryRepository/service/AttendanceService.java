package com.matthew.LibraryRepository.service;

import com.matthew.LibraryRepository.DTO.AttendanceLogResponse;
import com.matthew.LibraryRepository.entity.AttendanceLog;
import com.matthew.LibraryRepository.repository.AttendanceLogRepository;
import com.matthew.LibraryRepository.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceLogRepository attendanceLogRepository;
    private final StudentRepository studentRepository;

    public AttendanceService(AttendanceLogRepository attendanceLogRepository,
                             StudentRepository studentRepository) {
        this.attendanceLogRepository = attendanceLogRepository;
        this.studentRepository = studentRepository;
    }

    private AttendanceLogResponse toResponse(AttendanceLog a) {
        String status;
        if (a.getTimeOut() != null) {
            status = "DONE";
        } else if (a.getTimeIn().toLocalDate().equals(LocalDate.now())) {
            status = "INSIDE";
        } else {
            status = "NO TIME OUT";
        }
        return new AttendanceLogResponse(
                a.getId(),
                a.getStudent().getId(),
                a.getStudent().getFirstName() + " " + a.getStudent().getLastName(),
                a.getStudent().getStudentNumber(),
                a.getTimeIn(),
                a.getTimeOut(),
                status);
    }

    public List<AttendanceLogResponse> getAll(LocalDate date) {
        List<AttendanceLog> list = (date == null)
                ? attendanceLogRepository.findAllByOrderByTimeInDesc()
                : attendanceLogRepository.findByTimeInBetweenOrderByTimeInDesc(
                date.atStartOfDay(), date.plusDays(1).atStartOfDay());
        return list.stream().map(this::toResponse).toList();
    }

    public List<AttendanceLogResponse> getInsideNow() {
        LocalDate today = LocalDate.now();
        return attendanceLogRepository.findByTimeOutIsNullOrderByTimeInDesc().stream()
                .filter(a -> a.getTimeIn().toLocalDate().equals(today))
                .map(this::toResponse)
                .toList();
    }

    public List<AttendanceLogResponse> getByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }
        return attendanceLogRepository.findByStudentIdOrderByTimeInDesc(studentId)
                .stream().map(this::toResponse).toList();
    }
} 