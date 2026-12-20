package com.matthew.LibraryRepository.service;

import com.matthew.LibraryRepository.entity.LibraryBook;
import com.matthew.LibraryRepository.repository.LibraryBookRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;


@Service
public class LibraryBookService {

    private final LibraryBookRepository libraryBookRepository;

    public LibraryBookService(LibraryBookRepository repo) {
        this.libraryBookRepository = repo;
    }

    public List<LibraryBook> getAllBooks() {
        return libraryBookRepository.findAll();
    }

    public LibraryBook getBooksById(Long id) {
        return libraryBookRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
    }

    public List<LibraryBook> search(String keyword) {
        return libraryBookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrBookCodeContainingIgnoreCase(
                keyword, keyword, keyword);
    }

    @Transactional
    public LibraryBook add(LibraryBook book) {
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        if (book.getAvailableCopies() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Copies cannot be negative");
        }
        book.setId(null);
        LibraryBook saved = libraryBookRepository.save(book);
        saved.setBookCode(String.format("BK%03d", saved.getId()));
        return libraryBookRepository.save(saved);
    }

    public LibraryBook update(Long id, LibraryBook updated) {
        LibraryBook book = getBooksById(id);
        book.setTitle(updated.getTitle());
        book.setAuthor(updated.getAuthor());
        book.setYear(updated.getYear());
        book.setAvailableCopies(updated.getAvailableCopies());
        book.setFileName(updated.getFileName());
        return libraryBookRepository.save(book);
    }

    public void delete(Long id) {
        getBooksById(id);
        libraryBookRepository.deleteById(id);
    }


}