package com.matthew.LibraryRepository.controller;

import com.matthew.LibraryRepository.DTO.BorrowRecordResponse;
import com.matthew.LibraryRepository.entity.BorrowRecord;
import com.matthew.LibraryRepository.service.ReservationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/borrow-records")
public class BorrowRecordController {
    private final ReservationService reservationService;

    public BorrowRecordController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<BorrowRecordResponse> getAll(){
        return reservationService.getAllBorrowRecords();
    }

    @PutMapping("/{id}/return")
    public BorrowRecordResponse returnBook(@PathVariable Long id){
        return reservationService.returnBook(id);
    }

    @GetMapping("/student/{studentId}")
    public List<BorrowRecordResponse> history(@PathVariable Long studentId) {
        return reservationService.getBorrowHistory(studentId);
    }
}
