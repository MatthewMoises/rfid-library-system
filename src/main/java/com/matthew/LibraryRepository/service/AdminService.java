package com.matthew.LibraryRepository.service;

import com.matthew.LibraryRepository.DTO.AdminLoginRequest;
import com.matthew.LibraryRepository.DTO.AdminResponse;
import com.matthew.LibraryRepository.entity.Admin;
import com.matthew.LibraryRepository.repository.AdminRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminService {

    private final AdminRepository repo;

    public AdminService(AdminRepository repo) {
        this.repo = repo;
    }

    public AdminResponse login(AdminLoginRequest req) {
        Admin a = repo.findByEmail(req.email()).orElse(null);
        if (a == null || !a.getPassword().equals(req.password())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return new AdminResponse(a.getId(), a.getFirstName(), a.getLastName(), a.getEmail());
    }
}