package com.matthew.LibraryRepository.controller;

import com.matthew.LibraryRepository.DTO.BorrowRecordResponse;
import com.matthew.LibraryRepository.DTO.ReservationRequest;
import com.matthew.LibraryRepository.DTO.ReservationResponse;
import com.matthew.LibraryRepository.entity.Reservation;
import com.matthew.LibraryRepository.service.ReservationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {
    private final ReservationService reservationService;


    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }
    @PostMapping
    public ReservationResponse reserve(@RequestBody ReservationRequest req) {
        return reservationService.reserve(req);
    }

    @GetMapping
    public List<ReservationResponse> getAll(@RequestParam(required = false) Reservation.Status status) {
        return reservationService.getAll(status);
    }

    @GetMapping("/student/{studentId}")
    public List<ReservationResponse> mine(@PathVariable Long studentId) {
        return reservationService.getByStudent(studentId);
    }

    @PutMapping("/{id}/approve")
    public BorrowRecordResponse approve(@PathVariable Long id) {
        return reservationService.approve(id);
    }

    @PutMapping("/{id}/reject")
    public ReservationResponse reject(@PathVariable Long id) {
        return reservationService.reject(id);
    }

    @PutMapping("/{id}/cancel")
    public ReservationResponse cancel(@PathVariable Long id, @RequestParam Long studentId){
        return reservationService.cancel(id, studentId);
    }
}
