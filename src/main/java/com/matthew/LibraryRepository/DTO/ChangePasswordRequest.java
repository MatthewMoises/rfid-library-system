package com.matthew.LibraryRepository.DTO;

public record ChangePasswordRequest(String oldPassword, String newPassword) {

}