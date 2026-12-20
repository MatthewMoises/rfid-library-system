package com.matthew.LibraryRepository.DTO;

public record StudentRfidResponse(Long id, String studentNumber, String firstName, String lastName, String rfidUid) {}