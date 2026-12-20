package com.matthew.LibraryRepository.repository;

import com.matthew.LibraryRepository.entity.LibraryBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LibraryBookRepository extends JpaRepository<LibraryBook, Long> {

    List<LibraryBook> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrBookCodeContainingIgnoreCase(
            String title, String author, String bookCode);
}
