package com.movie.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.movie.booking.ai.DemandPredictor;
import com.movie.booking.dto.MovieDTO;
import com.movie.booking.entity.*;
import com.movie.booking.repository.BookingRepository;
import com.movie.booking.repository.FraudLogRepository;
import com.movie.booking.repository.SeatRepository;
import com.movie.booking.repository.UserRepository;
import com.movie.booking.service.AIService;
import com.movie.booking.service.BookingService;
import com.movie.booking.service.MovieService;
import com.movie.booking.service.ShowService;
import com.movie.booking.util.QRCodeGenerator;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final MovieService movieService;
    private final ShowService showService;
    private final BookingService bookingService;
    private final AIService aiService;
    private final UserRepository userRepository;
    private final FraudLogRepository fraudLogRepository;
    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final QRCodeGenerator qrCodeGenerator;
    private final ObjectMapper objectMapper;

    @org.springframework.beans.factory.annotation.Autowired
    private com.movie.booking.util.ImageUploadUtil imageUploadUtil;

    @org.springframework.beans.factory.annotation.Autowired
    private com.movie.booking.repository.MovieRepository movieRepository;

    public AdminController(MovieService movieService,
                           ShowService showService,
                           BookingService bookingService,
                           AIService aiService,
                           UserRepository userRepository,
                           FraudLogRepository fraudLogRepository,
                           SeatRepository seatRepository,
                           BookingRepository bookingRepository,
                           QRCodeGenerator qrCodeGenerator) {
        this.movieService = movieService;
        this.showService = showService;
        this.bookingService = bookingService;
        this.aiService = aiService;
        this.userRepository = userRepository;
        this.fraudLogRepository = fraudLogRepository;
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.qrCodeGenerator = qrCodeGenerator;

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @PostMapping(value = "/movies/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadMovie(
            @RequestParam("title") String title,
            @RequestParam("genre") String genre,
            @RequestParam("language") String language,
            @RequestParam("duration") Integer duration,
            @RequestParam("description") String description,
            @RequestParam("rating") Double rating,
            @RequestParam("releaseDate") String releaseDateStr,
            @RequestParam(value = "posterFile", required = false) MultipartFile posterFile) {
        try {
            System.out.println("Movie poster upload started: " + title);
            String imagePath = null;
            if (posterFile != null && !posterFile.isEmpty()) {
                imagePath = imageUploadUtil.saveImage(posterFile);
                System.out.println("Movie poster uploaded successfully for: " + title);
            } else {
                System.out.println("Movie poster missing for: " + title);
            }

            java.time.LocalDate releaseDate = java.time.LocalDate.now();
            if (releaseDateStr != null && !releaseDateStr.trim().isEmpty()) {
                releaseDate = java.time.LocalDate.parse(releaseDateStr);
            }

            Movie movie = new Movie(
                    title,
                    genre,
                    language,
                    duration,
                    description,
                    rating != null ? rating : 0.0,
                    imagePath,
                    releaseDate
            );

            Movie savedMovie = movieRepository.save(movie);
            return ResponseEntity.ok(savedMovie);
        } catch (Exception e) {
            System.err.println("File upload failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping(value = "/movies", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> addMovie(
            @RequestPart("movie") String movieJson,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            MovieDTO dto = objectMapper.readValue(movieJson, MovieDTO.class);
            Movie movie = movieService.addMovie(dto, file);
            return ResponseEntity.ok(movie);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping(value = "/movies/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateMovie(
            @PathVariable Long id,
            @RequestPart("movie") String movieJson,
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            MovieDTO dto = objectMapper.readValue(movieJson, MovieDTO.class);
            Movie movie = movieService.updateMovie(id, dto, file);
            return ResponseEntity.ok(movie);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/movies/{id}")
    public ResponseEntity<?> deleteMovie(@PathVariable Long id) {
        try {
            movieService.deleteMovie(id);
            return ResponseEntity.ok(Map.of("message", "Movie deleted successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/theaters")
    public ResponseEntity<?> addTheater(@RequestBody Theater theater) {
        return ResponseEntity.ok(showService.addTheater(theater));
    }

    @PostMapping("/theaters/{theaterId}/screens")
    public ResponseEntity<?> addScreen(
            @PathVariable Long theaterId,
            @RequestBody Map<String, Object> payload) {
        try {
            String name = (String) payload.get("name");
            Integer totalSeats = (Integer) payload.get("totalSeats");
            Screen screen = showService.addScreen(theaterId, name, totalSeats);
            return ResponseEntity.ok(screen);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/shows")
    public ResponseEntity<?> addShow(@RequestBody Map<String, Object> payload) {
        try {
            Long movieId = Long.valueOf(payload.get("movieId").toString());
            Long screenId = Long.valueOf(payload.get("screenId").toString());
            LocalDateTime showTime = LocalDateTime.parse(payload.get("showTime").toString());
            Double price = Double.valueOf(payload.get("price").toString());

            Show show = showService.addShow(movieId, screenId, showTime, price);
            return ResponseEntity.ok(show);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/shows/{id}")
    public ResponseEntity<?> deleteShow(@PathVariable Long id) {
        try {
            showService.deleteShow(id);
            return ResponseEntity.ok(Map.of("message", "Show deleted successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private User getAuthenticatedUser() {
        org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new RuntimeException("User not authenticated.");
        }
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("User profile not found."));
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }

    @PostMapping("/users/{userId}/status")
    public ResponseEntity<?> toggleUserStatus(
            @PathVariable Long userId,
            @RequestBody Map<String, String> payload) {
        try {
            String statusStr = payload.get("status");
            UserStatus status = UserStatus.valueOf(statusStr.toUpperCase());
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Cannot suspend or ban administrative accounts."));
            }

            user.setStatus(status);
            userRepository.save(user);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Long userId) {
        try {
            User currentUser = getAuthenticatedUser();
            if (currentUser.getId().equals(userId)) {
                return ResponseEntity.badRequest().body(Map.of("error", "You cannot delete your own account."));
            }
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            user.setStatus(UserStatus.DELETED);
            userRepository.save(user);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/fraud/logs")
    public ResponseEntity<List<FraudLog>> getFraudLogs() {
        return ResponseEntity.ok(fraudLogRepository.findAllByOrderByTimestampDesc());
    }

    @PostMapping("/tickets/verify")
    public ResponseEntity<?> verifyTicket(@RequestBody Map<String, String> payload) {
        try {
            String qrPayload = payload.get("qrPayload");
            if (qrPayload == null || qrPayload.trim().isEmpty()) {
                return ResponseEntity.ok(Map.of("valid", false, "message", "QR payload cannot be empty."));
            }

            Map<?, ?> qrMap = objectMapper.readValue(qrPayload, Map.class);
            Long bookingId = Long.valueOf(qrMap.get("bookingId").toString());
            String ticketId = (String) qrMap.get("ticketId");
            long timestamp = Long.parseLong(qrMap.get("timestamp").toString());
            String clientSignature = (String) qrMap.get("signature");

            String serverSignPayload = bookingId + ":" + ticketId + ":" + timestamp;
            String computedSignature = qrCodeGenerator.generateSignature(serverSignPayload);

            if (computedSignature == null || !computedSignature.equalsIgnoreCase(clientSignature)) {
                return ResponseEntity.ok(Map.of("valid", false, "message", "Rejected fake/tampered ticket QR code signature."));
            }

            Booking booking = bookingRepository.findById(bookingId)
                    .orElseThrow(() -> new RuntimeException("Booking not found."));

            List<Seat> seats = seatRepository.findByBookingId(booking.getId());
            String seatList = seats.stream().map(Seat::getSeatNumber).collect(Collectors.joining(", "));

            return ResponseEntity.ok(Map.of(
                    "valid", true,
                    "ticketId", ticketId,
                    "ticketStatus", booking.getStatus(),
                    "movieName", booking.getShow().getMovie().getTitle(),
                    "theater", booking.getShow().getScreen().getTheater().getName(),
                    "seats", seatList,
                    "customer", booking.getUser().getName(),
                    "showTime", booking.getShow().getShowTime().toString()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("valid", false, "message", "Verification failed: " + e.getMessage()));
        }
    }

    @GetMapping("/analytics/dashboard")
    public ResponseEntity<?> getDashboardStats() {
        List<Booking> allBookings = bookingRepository.findAll();
        List<Show> activeShows = showService.getAllShows();

        double totalRevenue = allBookings.stream()
                .filter(b -> b.getStatus().equalsIgnoreCase("CONFIRMED"))
                .mapToDouble(Booking::getTotalPrice)
                .sum();

        long confirmedCount = allBookings.stream()
                .filter(b -> b.getStatus().equalsIgnoreCase("CONFIRMED"))
                .count();

        long cancelledCount = allBookings.stream()
                .filter(b -> b.getStatus().equalsIgnoreCase("CANCELLED"))
                .count();

        List<Map<String, Object>> showPredictions = activeShows.stream()
                .map(show -> {
                    DemandPredictor.PredictionResult prediction = aiService.predictShowDemand(show.getId());
                    Map<String, Object> item = new HashMap<>();
                    item.put("showId", show.getId());
                    item.put("movie", show.getMovie().getTitle());
                    item.put("time", show.getShowTime());
                    item.put("price", show.getPrice());
                    item.put("expectedOccupancy", prediction.getExpectedOccupancyRate());
                    item.put("expectedSeatsSold", prediction.getExpectedSeatsSold());
                    item.put("projectedRevenue", prediction.getProjectedRevenue());
                    item.put("demandLevel", prediction.getDemandLevel());
                    return item;
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "totalRevenue", totalRevenue,
                "totalBookings", confirmedCount,
                "totalCancellations", cancelledCount,
                "predictions", showPredictions
        ));
    }

    @GetMapping("/reports/export")
    public ResponseEntity<byte[]> exportBookingsCSV() {
        List<Booking> bookings = bookingRepository.findAll();
        StringBuilder csv = new StringBuilder();
        csv.append("Booking ID,Customer Name,Customer Email,Movie,Theater,Price,Booking Time,Status\n");

        for (Booking b : bookings) {
            csv.append(String.format("MOV-%d,%s,%s,%s,%s,$%.2f,%s,%s\n",
                    b.getId(),
                    b.getUser().getName().replace(",", " "),
                    b.getUser().getEmail().replace(",", " "),
                    b.getShow().getMovie().getTitle().replace(",", " "),
                    b.getShow().getScreen().getTheater().getName().replace(",", " "),
                    b.getTotalPrice(),
                    b.getBookingTime() != null ? b.getBookingTime().toString() : "N/A",
                    b.getStatus()
            ));
        }

        byte[] csvBytes = csv.toString().getBytes();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.valueOf("text/csv"));
        headers.setContentDispositionFormData("attachment", "bookings-report.csv");
        headers.setContentLength(csvBytes.length);

        return ResponseEntity.ok()
                .headers(headers)
                .body(csvBytes);
    }
}
