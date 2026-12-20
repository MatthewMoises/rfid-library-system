package com.matthew.LibraryRepository.controller;

import com.matthew.LibraryRepository.DTO.AdminLoginRequest;
import com.matthew.LibraryRepository.DTO.AdminResponse;
import com.matthew.LibraryRepository.service.AdminService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admins")
public class AdminController {

    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @PostMapping("/login")
    public AdminResponse login(@RequestBody AdminLoginRequest req) {
        return service.login(req);
    }
}