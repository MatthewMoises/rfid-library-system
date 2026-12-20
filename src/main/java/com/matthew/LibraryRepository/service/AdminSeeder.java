package com.matthew.LibraryRepository.service;

import com.matthew.LibraryRepository.entity.Admin;
import com.matthew.LibraryRepository.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder implements ApplicationRunner {

    private final AdminRepository repo;
    private final String email;
    private final String password;

    public AdminSeeder(AdminRepository repo,
                       @Value("${admin.seed.email}") String email,
                       @Value("${admin.seed.password}") String password) {
        this.repo = repo;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (repo.existsByEmail(email)) return;
        Admin a = new Admin();
        a.setFirstName("Library");
        a.setLastName("Admin");
        a.setEmail(email);
        a.setPassword(password);
        repo.save(a);
    }
}