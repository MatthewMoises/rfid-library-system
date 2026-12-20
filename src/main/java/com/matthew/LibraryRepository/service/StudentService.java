package com.matthew.LibraryRepository.service;

import com.matthew.LibraryRepository.DTO.*;
import com.matthew.LibraryRepository.entity.Student;
import com.matthew.LibraryRepository.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository repo, PasswordEncoder passwordEncoder) {
        this.studentRepository = repo;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Student> getAllStudent(){
        return studentRepository.findAll();
    }

    public StudentResponse signUp(Student student) {
        String number = student.getStudentNumber() == null ? "" : student.getStudentNumber().trim();

        if (number.isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student is number is required");
        }
        if (student.getPassword() == null || student.getPassword().length() < 6){
            throw  new ResponseStatusException(HttpStatus.CONFLICT, "Password must be at least 6 characters");
        }
        if (studentRepository.existsByStudentNumber(number)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student number already registered");
        }
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already used");
        }

        student.setId(null);
        student.setStudentNumber(number);
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        Student saved = studentRepository.save(student);
        return new StudentResponse(saved.getId(), saved.getStudentNumber(), saved.getFirstName(), saved.getLastName(), saved.getEmail());
    }

    public StudentResponse login(StudentLoginRequest req) {
        Student student = studentRepository.findByEmail(req.getEmail()).orElse(null);
        if (student == null || !passwordEncoder.matches(req.getPassword(), student.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        return new StudentResponse(student.getId(), student.getStudentNumber(), student.getFirstName(), student.getLastName(), student.getEmail());
    }
    private Student getStudent(Long id){
        return studentRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "student not found!"));
    }
    public void changePassword(Long id, ChangePasswordRequest request){
        Student student = getStudent(id);

        if (!passwordEncoder.matches(request.oldPassword(), student.getPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Old password is incorrect");
        }
        if (request.newPassword() == null || request.newPassword().length() < 6){
            throw  new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be at least 6 characters");
        }

        student.setPassword(passwordEncoder.encode(request.newPassword()));
        studentRepository.save(student);
    }
    private StudentResponse toResponse(Student student){
        return new StudentResponse(student.getId(), student.getStudentNumber(), student.getFirstName(), student.getLastName(), student.getEmail());
    }
    public StudentResponse getProfile(Long id){
        return toResponse(getStudent(id));
    }
    public StudentResponse updateProfile(Long id, UpdateProfileRequest request){
        Student student = getStudent(id);

         String firstName = request.firstName() == null ? "" : request.firstName().trim();
         String lastName = request.lastName() == null ? "" : request.lastName().trim();
         String email = request.email() == null ? "" : request.email().trim();

         if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()){
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All fields are required");
         }
         if (!student.getEmail().equalsIgnoreCase(email) && studentRepository.existsByEmail(email)){
             throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already used");
         }
         student.setFirstName(firstName);
         student.setLastName(lastName);
         student.setEmail(email);
         return toResponse(studentRepository.save(student));
    }

    public StudentResponse assignRfid(Long id, AssignRfidRequest request) {
        Student student = getStudent(id);
        String uid = request.rfidUid() == null ? "" : request.rfidUid().trim().toUpperCase();

        if (uid.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "RFID UID is required");
        }
        if (studentRepository.existsByRfidUid(uid) && !uid.equals(student.getRfidUid())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Card already assigned to another student");
        }
        student.setRfidUid(uid);
        return toResponse(studentRepository.save(student));
    }

    public List<StudentRfidResponse> getAllWithRfid() {
        return studentRepository.findAll().stream()
                .map(s -> new StudentRfidResponse(s.getId(), s.getStudentNumber(),
                        s.getFirstName(), s.getLastName(), s.getRfidUid()))
                .toList();
    }
}