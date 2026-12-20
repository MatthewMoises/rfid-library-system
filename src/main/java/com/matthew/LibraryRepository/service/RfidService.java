package com.matthew.LibraryRepository.service;

import com.matthew.LibraryRepository.DTO.BorrowRecordResponse;
import com.matthew.LibraryRepository.DTO.RfidScanResponse;
import com.matthew.LibraryRepository.entity.AttendanceLog;
import com.matthew.LibraryRepository.entity.Reservation;
import com.matthew.LibraryRepository.entity.Student;
import com.matthew.LibraryRepository.repository.AttendanceLogRepository;
import com.matthew.LibraryRepository.repository.ReservationRepository;
import com.matthew.LibraryRepository.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class RfidService {

    private static final int MAX_APPROVALS_PER_TAP = 3;
    private static final int DEBOUNCE_SECONDS = 5;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final StudentRepository studentRepository;
    private final AttendanceLogRepository attendanceLogRepository;
    private final ReservationRepository reservationRepository;
    private final ReservationService reservationService;

    public RfidService(StudentRepository studentRepository,
                       AttendanceLogRepository attendanceLogRepository,
                       ReservationRepository reservationRepository,
                       ReservationService reservationService) {
        this.studentRepository = studentRepository;
        this.attendanceLogRepository = attendanceLogRepository;
        this.reservationRepository = reservationRepository;
        this.reservationService = reservationService;
    }

    private static String fit(String s) {                 // para kasya sa 16 chars ng LCD
        return s.length() <= 16 ? s : s.substring(0, 16);
    }

    // WAG lagyan ng @Transactional ito. Bawat approve() ay may sarili nang transaction.
    public synchronized RfidScanResponse scan(String rawUid) {
        String uid = rawUid == null ? "" : rawUid.trim().toUpperCase();

        Student student = studentRepository.findByRfidUid(uid).orElse(null);
        if (student == null) {
            return new RfidScanResponse(false, "UNKNOWN_CARD", "Card not", "registered", 0);
        }

        LocalDateTime now = LocalDateTime.now();
        AttendanceLog latest = attendanceLogRepository
                .findFirstByStudentIdOrderByIdDesc(student.getId()).orElse(null);

        // 1. Doble ang basa: ignorahin ang scan sa loob ng 5 segundo
        if (latest != null) {
            LocalDateTime lastEvent = latest.getTimeOut() != null ? latest.getTimeOut() : latest.getTimeIn();
            if (lastEvent.plusSeconds(DEBOUNCE_SECONDS).isAfter(now)) {
                return new RfidScanResponse(false, "IGNORED", "Already scanned", "Please wait", 0);
            }
        }

        // 2. Nasa loob ba? Open log mula ngayong araw lang. Kung kahapon pa ang open log
        //    (nakalimutang mag-scan out), iiwan itong walang timeOut at gagawa ng bago.
        boolean inside = latest != null
                && latest.getTimeOut() == null
                && latest.getTimeIn().toLocalDate().equals(now.toLocalDate());

        if (inside) {
            latest.setTimeOut(now);
            attendanceLogRepository.save(latest);
            return new RfidScanResponse(true, "TIME_OUT",
                    fit("Goodbye " + student.getFirstName()), "Time out " + now.format(TIME_FMT), 0);
        }

        // 3. TIME IN
        AttendanceLog log = new AttendanceLog();
        log.setStudent(student);
        log.setTimeIn(now);
        attendanceLogRepository.save(log);

        // 4. I-approve ang PENDING reservations (hanggang 3)
        List<Reservation> pending = reservationRepository
                .findByStudentIdAndStatusOrderByReservedAtAsc(student.getId(), Reservation.Status.PENDING);

        List<String> approvedTitles = new ArrayList<>();
        for (Reservation r : pending) {
            if (approvedTitles.size() >= MAX_APPROVALS_PER_TAP) break;
            try {
                BorrowRecordResponse b = reservationService.approve(r.getId());
                approvedTitles.add(b.bookTitle());
            } catch (ResponseStatusException e) {
                // walang copy na o hindi na pending, laktawan
            }
        }

        String line1 = fit("Welcome " + student.getFirstName());
        String line2;
        if (!approvedTitles.isEmpty()) {
            line2 = approvedTitles.size() == 1
                    ? fit(approvedTitles.get(0))
                    : approvedTitles.size() + " books approved";
        } else if (!pending.isEmpty()) {
            line2 = "No copies avail.";
        } else {
            line2 = "Time in " + now.format(TIME_FMT);
        }
        return new RfidScanResponse(true, "TIME_IN", line1, line2, approvedTitles.size());
    }
}
