package com.movie.booking.controller;

import com.movie.booking.entity.Screen;
import com.movie.booking.entity.Seat;
import com.movie.booking.entity.Show;
import com.movie.booking.entity.Theater;
import com.movie.booking.entity.User;
import com.movie.booking.repository.UserRepository;
import com.movie.booking.service.ShowService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowService showService;
    private final UserRepository userRepository;

    public ShowController(ShowService showService, UserRepository userRepository) {
        this.showService = showService;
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

    @GetMapping
    public ResponseEntity<List<Show>> getAllShows() {
        return ResponseEntity.ok(showService.getAllShows());
    }

    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<Show>> getShowsByMovie(@PathVariable Long movieId) {
        return ResponseEntity.ok(showService.getShowsByMovie(movieId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getShowById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(showService.getShowById(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{showId}/seats")
    public ResponseEntity<List<Seat>> getSeatsForShow(@PathVariable Long showId) {
        return ResponseEntity.ok(showService.getSeatsForShow(showId));
    }

    @GetMapping("/theaters")
    public ResponseEntity<List<Theater>> getAllTheaters() {
        return ResponseEntity.ok(showService.getAllTheaters());
    }

    @GetMapping("/theaters/{theaterId}/screens")
    public ResponseEntity<List<Screen>> getScreensByTheater(@PathVariable Long theaterId) {
        return ResponseEntity.ok(showService.getScreensByTheater(theaterId));
    }

    @PostMapping("/{showId}/reserve")
    public ResponseEntity<?> reserveSeats(
            @PathVariable Long showId,
            @RequestBody Map<String, List<String>> payload) {
        try {
            User user = getAuthenticatedUser();
            List<String> seats = payload.get("seatNumbers");
            if (seats == null || seats.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "No seatNumbers provided."));
            }
            List<Seat> reserved = showService.reserveSeats(showId, seats, user);
            return ResponseEntity.ok(reserved);
        } catch (Exception e) {
            return ResponseEntity.status(409).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{showId}/release")
    public ResponseEntity<?> releaseSeats(
            @PathVariable Long showId,
            @RequestBody Map<String, List<String>> payload) {
        try {
            User user = getAuthenticatedUser();
            List<String> seats = payload.get("seatNumbers");
            if (seats == null || seats.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "No seatNumbers provided."));
            }
            showService.releaseSeats(showId, seats, user);
            return ResponseEntity.ok(Map.of("message", "Seats released successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
