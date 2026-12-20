package com.matthew.LibraryRepository.controller;

import com.matthew.LibraryRepository.entity.LibraryBook;
import com.matthew.LibraryRepository.service.LibraryBookService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.UUID;


@RestController
@RequestMapping("/books")
public class LibraryBookController {

    private final LibraryBookService libraryBookService;

    public LibraryBookController(LibraryBookService service) {
        this.libraryBookService = service;
    }

    @GetMapping
    public List<LibraryBook> getAll() { return libraryBookService.getAllBooks(); }

    @GetMapping("/search")
    public List<LibraryBook> search(@RequestParam String keyword) { return libraryBookService.search(keyword); }

    @GetMapping("/{id}")
    public LibraryBook getOne(@PathVariable Long id) { return libraryBookService.getBooksById(id); }

    @PostMapping
    public LibraryBook add(@RequestBody LibraryBook book) { return libraryBookService.add(book); }

    @PutMapping("/{id}")
    public LibraryBook update(@PathVariable Long id, @RequestBody LibraryBook book) {
        return libraryBookService.update(id, book);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { libraryBookService.delete(id); }

    @GetMapping("/view/{id}")
    public ResponseEntity<Resource> viewBook(@PathVariable Long id) throws IOException {

        LibraryBook libraryBook = libraryBookService.getBooksById(id);

        Path path = Paths.get("uploads", libraryBook.getFileName());

        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + libraryBook.getFileName() + "\"")
                .body(resource);
    }

    @GetMapping("download/{id}")
    public ResponseEntity<Resource> downloadBook(@PathVariable Long id) throws IOException{
        LibraryBook libraryBook = libraryBookService.getBooksById(id);

        Path path = Paths.get("uploads/" + libraryBook.getFileName());
        Resource resource = new UrlResource(path.toUri());

        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + libraryBook.getFileName() + "\"")
                .body(resource);
    }

    @PostMapping("/upload")
    public Map<String, String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No file selected");
        }
        String original = file.getOriginalFilename();
        if (original == null || !original.toLowerCase().endsWith(".pdf")
                || !"application/pdf".equals(file.getContentType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only PDF files are allowed");
        }

        String savedName = UUID.randomUUID() + ".pdf";
        Path dir = Paths.get("uploads");
        Files.createDirectories(dir);
        Files.copy(file.getInputStream(), dir.resolve(savedName));

        return Map.of("fileName", savedName);
    }

}
