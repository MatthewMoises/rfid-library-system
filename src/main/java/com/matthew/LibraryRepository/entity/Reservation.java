package com.matthew.LibraryRepository.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Reservation {

    public enum Status {PENDING, APPROVED, REJECTED, CANCELLED}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String reservationCode;

    @ManyToOne(optional = false)
    private Student student;

    @ManyToOne(optional = false)
    private LibraryBook book;

    private LocalDateTime reservedAt;

    @Enumerated(EnumType.STRING)
    private Status status;

    public Reservation() {
    }

    public Reservation(Student student, LibraryBook book, LocalDateTime reservedAt, Status status) {
        this.student = student;
        this.book = book;
        this.reservedAt = reservedAt;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public String getReservationCode() {
        return reservationCode;
    }

    public Student getStudent() {
        return student;
    }

    public LibraryBook getBook() {
        return book;
    }

    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    public Status getStatus() {
        return status;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setReservationCode(String reservationCode) {
        this.reservationCode = reservationCode;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public void setBook(LibraryBook book) {
        this.book = book;
    }

    public void setReservedAt(LocalDateTime reservedAt) {
        this.reservedAt = reservedAt;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
