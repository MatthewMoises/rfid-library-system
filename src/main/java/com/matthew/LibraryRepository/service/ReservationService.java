package com.matthew.LibraryRepository.service;

import com.matthew.LibraryRepository.DTO.BorrowRecordResponse;
import com.matthew.LibraryRepository.DTO.ReservationRequest;
import com.matthew.LibraryRepository.DTO.ReservationResponse;
import com.matthew.LibraryRepository.entity.BorrowRecord;
import com.matthew.LibraryRepository.entity.LibraryBook;
import com.matthew.LibraryRepository.entity.Reservation;
import com.matthew.LibraryRepository.entity.Student;
import com.matthew.LibraryRepository.repository.BorrowRecordRepository;
import com.matthew.LibraryRepository.repository.LibraryBookRepository;
import com.matthew.LibraryRepository.repository.ReservationRepository;
import com.matthew.LibraryRepository.repository.StudentRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationService {
    private final ReservationRepository reservationRepository;
    private final StudentRepository studentRepository;
    private final LibraryBookRepository libraryBookRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private static final int LOAN_DAYS = 7;

    public ReservationService(ReservationRepository reservationRepository, StudentRepository studentRepository, LibraryBookRepository libraryBookRepository, BorrowRecordRepository borrowRecordRepository, BorrowRecordRepository borrowRecordRepository1) {
        this.reservationRepository = reservationRepository;
        this.studentRepository = studentRepository;
        this.libraryBookRepository = libraryBookRepository;
        this.borrowRecordRepository = borrowRecordRepository1;
    }

    private Reservation getReservation(Long id) {
        return reservationRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Reservation not found"));
    }

    private BorrowRecordResponse toBorrowResponse(BorrowRecord book) {
        return new BorrowRecordResponse(
                book.getId(),
                book.getReservation().getReservationCode(),
                book.getStudent().getId(),
                book.getStudent().getFirstName() + " " + book.getStudent().getLastName(),
                book.getBook().getBookCode(),
                book.getBook().getTitle(),
                book.getBorrowDate(),
                book.getDueDate(),
                book.getReturnDate(),
                book.getStatus().name());
    }
    @Transactional
    public BorrowRecordResponse approve(Long reservationId){
        Reservation reserve = getReservation(reservationId);
        if (reserve.getStatus() != Reservation.Status.PENDING){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Reservation is already " + reserve.getStatus());
        }
        LibraryBook book = reserve.getBook();
        if (book.getAvailableCopies() <= 0){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No Available Copies");
        }
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        libraryBookRepository.save(book);

        reserve.setStatus(Reservation.Status.APPROVED);
        reservationRepository.save(reserve);

        BorrowRecord borrowRecord = new BorrowRecord();
        borrowRecord.setReservation(reserve);
        borrowRecord.setStudent(reserve.getStudent());
        borrowRecord.setBook(book);
        borrowRecord.setBorrowDate(LocalDate.now());                          // Borrow Date
        borrowRecord.setDueDate(LocalDate.now().plusDays(LOAN_DAYS));         // Due Date
        borrowRecord.setStatus(BorrowRecord.Status.BORROWED);

        return toBorrowResponse(borrowRecordRepository.save(borrowRecord));
    }
    private ReservationResponse toResponse(Reservation reserve){
        return new ReservationResponse(
                reserve.getId(),
                reserve.getReservationCode(),
                reserve.getStatus().name(),
                reserve.getReservedAt(),
                reserve.getStudent().getFirstName() + " " + reserve.getStudent().getLastName(),
                reserve.getBook().getBookCode(),
                reserve.getBook().getTitle()
        );
    }

    @Transactional
    public ReservationResponse reject(Long reservationId) {
        Reservation reserve = getReservation(reservationId);

        if (reserve.getStatus() != Reservation.Status.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Reservation is already " + reserve.getStatus());
        }

        reserve.setStatus(Reservation.Status.REJECTED);
        return toResponse(reservationRepository.save(reserve));

    }

    @Transactional
    public ReservationResponse cancel(Long reservationId, Long studentId) {
        Reservation r = getReservation(reservationId);


        if (!r.getStudent().getId().equals(studentId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your reservation");
        }

        if (r.getStatus() != Reservation.Status.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending reservations can be cancelled");
        }

        r.setStatus(Reservation.Status.CANCELLED);
        return toResponse(reservationRepository.save(r));
    }
    public List<BorrowRecordResponse> getAllBorrowRecords() {
        return borrowRecordRepository.findAllByOrderByBorrowDateDescIdDesc()
                .stream().map(this::toBorrowResponse).toList();
    }

    @Transactional
    public BorrowRecordResponse returnBook(Long recordId) {
        BorrowRecord b = borrowRecordRepository.findById(recordId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Borrow record not found"));

        if (b.getStatus() == BorrowRecord.Status.RETURNED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already returned");
        }

        b.setReturnDate(LocalDate.now());
        b.setStatus(BorrowRecord.Status.RETURNED);

        LibraryBook book = b.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        libraryBookRepository.save(book);

        return toBorrowResponse(borrowRecordRepository.save(b));
    }
    @Transactional
    public ReservationResponse reserve(ReservationRequest request) {
        Student student = studentRepository.findById(request.studentId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));
        LibraryBook book = libraryBookRepository.findById(request.bookId()).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));

        if (reservationRepository.existsByStudentIdAndBookIdAndStatus(
                student.getId(), book.getId(), Reservation.Status.PENDING)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already reserved this book");
        }
        if (borrowRecordRepository.existsByStudentIdAndBookIdAndStatus(
                student.getId(), book.getId(), BorrowRecord.Status.BORROWED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You are still borrowing this book");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No Available Copies");
        }

        Reservation reserve = new Reservation();
        reserve.setStudent(student);
        reserve.setBook(book);
        reserve.setReservedAt(LocalDateTime.now());
        reserve.setStatus(Reservation.Status.PENDING);

        Reservation saved = reservationRepository.save(reserve);
        saved.setReservationCode(String.format("RES%03d", saved.getId()));
        return toResponse(reservationRepository.save(saved));
    }
    public List<ReservationResponse> getAll(Reservation.Status status) {
        List<Reservation> list = (status == null)
                ? reservationRepository.findAllByOrderByReservedAtDesc()
                : reservationRepository.findByStatusOrderByReservedAtDesc(status);
        return list.stream().map(this::toResponse).toList();
    }

    public List<ReservationResponse> getByStudent(Long studentId) {
        return reservationRepository.findByStudentIdOrderByReservedAtDesc(studentId)
                .stream().map(this::toResponse).toList();
    }

    public List<BorrowRecordResponse> getBorrowHistory(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found");
        }
        return borrowRecordRepository.findByStudentIdOrderByBorrowDateDescIdDesc(studentId)
                .stream().map(this::toBorrowResponse).toList();
    }
}
