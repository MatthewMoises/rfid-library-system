package com.matthew.LibraryRepository.repository;

import com.matthew.LibraryRepository.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findAllByOrderByReservedAtDesc();
    List<Reservation> findByStatusOrderByReservedAtDesc(Reservation.Status status);
    List<Reservation> findByStudentIdOrderByReservedAtDesc(Long studentId);
    boolean existsByStudentIdAndBookIdAndStatus(Long studentId, Long bookId, Reservation.Status status);
    List<Reservation> findByStudentIdAndStatusOrderByReservedAtAsc(Long studentId, Reservation.Status status);
}
