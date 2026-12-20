package com.matthew.LibraryRepository.DTO;

public record RfidScanResponse(boolean success, String action, String line1, String line2, int approvedCount) {}