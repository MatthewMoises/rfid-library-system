package com.matthew.LibraryRepository.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class BorrowRecord {

    public enum Status{BORROWED,RETURNED}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    private Reservation reservation;

    @ManyToOne(optional = false)
    private Student student;

    @ManyToOne(optional = false)
    private LibraryBook book;

    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    @Enumerated(EnumType.STRING)
    private Status status;

    public BorrowRecord() {
    }

    public BorrowRecord(Reservation reservation, Student student, LibraryBook book, LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate, Status status) {
        this.reservation = reservation;
        this.student = student;
        this.book = book;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public Student getStudent() {
        return student;
    }

    public LibraryBook getBook() {
        return book;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public void setBook(LibraryBook book) {
        this.book = book;
    }

    public void setBorrowDate(LocalDate borrowDate) {
        this.borrowDate = borrowDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
