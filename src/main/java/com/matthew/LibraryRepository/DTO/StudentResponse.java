package com.matthew.LibraryRepository.DTO;

public record StudentResponse(
        Long id,
        String studentNumber,
        String firstName,
        String lastName,
        String email) {
}

