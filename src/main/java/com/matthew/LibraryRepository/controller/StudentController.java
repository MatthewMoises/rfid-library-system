package com.matthew.LibraryRepository.controller;

import com.matthew.LibraryRepository.DTO.*;

import com.matthew.LibraryRepository.entity.Student;
import com.matthew.LibraryRepository.service.StudentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService service) {
        this.studentService = service;
    }
    @GetMapping
    public List<Student> getALlStudent(Student student){
        return studentService.getAllStudent();
    }

    @PostMapping("/signup")
    public StudentResponse signUp(@RequestBody Student student) {
        return studentService.signUp(student);
    }

    @PostMapping("/login")
    public StudentResponse login(@RequestBody StudentLoginRequest req) {
        return studentService.login(req);
    }

    @PutMapping("/{id}/password")
    public void changePassword(@PathVariable Long id, @RequestBody ChangePasswordRequest request){
        studentService.changePassword(id, request);
    }

    @GetMapping("/{id}")
    public StudentResponse profile(@PathVariable Long id){
        return studentService.getProfile(id);
    }

    @PutMapping("/{id}")
    public StudentResponse edit(@PathVariable Long id, @RequestBody UpdateProfileRequest request){
        return studentService.updateProfile(id, request);
    }

    @PutMapping("/{id}/rfid")
    public StudentResponse assignRfid(@PathVariable Long id, @RequestBody AssignRfidRequest request) {
        return studentService.assignRfid(id, request);
    }
    @GetMapping("/rfid-list")
    public List<StudentRfidResponse> rfidList() {
        return studentService.getAllWithRfid();
    }
}