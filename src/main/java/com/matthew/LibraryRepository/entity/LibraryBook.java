package com.matthew.LibraryRepository.entity;

import jakarta.persistence.*;

@Entity
public class LibraryBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String bookCode;

    private String title;
    private String author;
    private int year;
    private int availableCopies;
    private String fileName;

    public LibraryBook() {
    }

    public LibraryBook(String title, String author, int year, int availableCopies, String fileName) {
        this.title = title;
        this.author = author;
        this.year = year;
        this.availableCopies = availableCopies;
        this.fileName = fileName;
    }

    public Long getId() {
        return id;
    }

    public String getBookCode() {
        return bookCode;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public String getFileName() {
        return fileName;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setBookCode(String bookCode) {
        this.bookCode = bookCode;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = availableCopies;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
