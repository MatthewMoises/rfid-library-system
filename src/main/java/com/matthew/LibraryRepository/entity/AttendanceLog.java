package com.matthew.LibraryRepository.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class AttendanceLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Student student;

    private LocalDateTime timeIn;
    private LocalDateTime timeOut;

    public AttendanceLog() {
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public LocalDateTime getTimeIn() { return timeIn; }
    public LocalDateTime getTimeOut() { return timeOut; }

    public void setId(Long id) { this.id = id; }
    public void setStudent(Student student) { this.student = student; }
    public void setTimeIn(LocalDateTime timeIn) { this.timeIn = timeIn; }
    public void setTimeOut(LocalDateTime timeOut) { this.timeOut = timeOut; }

}
