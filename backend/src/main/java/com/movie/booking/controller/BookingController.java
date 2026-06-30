package com.movie.booking.controller;

import com.movie.booking.dto.BookingRequest;
import com.movie.booking.entity.Booking;
import com.movie.booking.entity.User;
import com.movie.booking.repository.UserRepository;
import com.movie.booking.service.BookingService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    public BookingController(BookingService bookingService, UserRepository userRepository) {
        this.bookingService = bookingService;
        this.userRepository = userRepository;
    }

    private User getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User not authenticated.");
        }
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User profile not found."));
    }

    @PostMapping
    public ResponseEntity<?> bookTicket(@RequestBody BookingRequest requestPayload, HttpServletRequest request) {
        try {
            User user = getAuthenticatedUser();
            String ipAddress = request.getRemoteAddr();
            Booking booking = bookingService.bookTickets(user, requestPayload, ipAddress);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<Booking>> getBookingHistory() {
        User user = getAuthenticatedUser();
        return ResponseEntity.ok(bookingService.getBookingHistory(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBookingById(@PathVariable Long id) {
        try {
            Booking booking = bookingService.getBookingById(id);
            return ResponseEntity.ok(booking);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        try {
            User user = getAuthenticatedUser();
            bookingService.cancelBooking(id, user);
            return ResponseEntity.ok(Map.of("message", "Ticket cancelled successfully. Refund processed."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadTicketPDF(@PathVariable Long id) {
        try {
            byte[] pdfBytes = bookingService.getTicketPDFBytes(id);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "ticket-MOV" + id + ".pdf");
            headers.setContentLength(pdfBytes.length);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(pdfBytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
