package com.matthew.LibraryRepository.repository;

import com.matthew.LibraryRepository.entity.AttendanceLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AttendanceLogRepository extends JpaRepository<AttendanceLog, Long> {


    Optional<AttendanceLog> findFirstByStudentIdAndTimeOutIsNullOrderByTimeInDesc(Long studentId);

    List<AttendanceLog> findAllByOrderByTimeInDesc();

    List<AttendanceLog> findByStudentIdOrderByTimeInDesc(Long studentId);

    List<AttendanceLog> findByTimeOutIsNullOrderByTimeInDesc();

    Optional<AttendanceLog> findFirstByStudentIdOrderByIdDesc(Long studentId);//
    List<AttendanceLog> findByTimeInBetweenOrderByTimeInDesc(LocalDateTime start, LocalDateTime end);

}