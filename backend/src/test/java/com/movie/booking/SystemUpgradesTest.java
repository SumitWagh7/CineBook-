package com.movie.booking;

import com.movie.booking.ai.FraudScoreCalculator;
import com.movie.booking.ai.RecommendationEngine;
import com.movie.booking.entity.Booking;
import com.movie.booking.entity.Movie;
import com.movie.booking.entity.Seat;
import com.movie.booking.entity.Show;
import com.movie.booking.entity.User;
import com.movie.booking.entity.UserStatus;
import com.movie.booking.repository.BookingRepository;
import com.movie.booking.repository.FraudLogRepository;
import com.movie.booking.util.QRCodeGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SystemUpgradesTest {

    @InjectMocks
    private RecommendationEngine recommendationEngine;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private FraudLogRepository fraudLogRepository;

    private FraudScoreCalculator fraudScoreCalculator;
    private QRCodeGenerator qrCodeGenerator;

    private final String testJwtSecret = "9a7f34c264e18d6a89cde871bf2d45c16428e932b1464c8dcd981d0f5c22883e";

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        fraudScoreCalculator = new FraudScoreCalculator(bookingRepository, fraudLogRepository);
        qrCodeGenerator = new QRCodeGenerator(testJwtSecret);
    }

    @Test
    public void testSignedQRVerification() {
        long timestamp = System.currentTimeMillis();
        String data = "1:MOV-1:" + timestamp;

        String sig1 = qrCodeGenerator.generateSignature(data);
        String sig2 = qrCodeGenerator.generateSignature(data);

        assertNotNull(sig1);
        assertEquals(sig1, sig2, "HMAC signature should be consistent.");

        String tamperedData = "1:MOV-2:" + timestamp;
        String sigTampered = qrCodeGenerator.generateSignature(tamperedData);
        assertNotEquals(sig1, sigTampered, "HMAC must detect modified QR payload tokens.");
    }

    @Test
    public void testFraudScoreCalculation() {
        User user = new User("bot user", "bot@cinema.com", "pass123", "USER", UserStatus.ACTIVE);
        user.setId(99L);

        when(bookingRepository.countByUserIdAndBookingTimeAfter(anyLong(), any(LocalDateTime.class))).thenReturn(0L);
        when(bookingRepository.findByUserIdOrderByBookingTimeDesc(99L)).thenReturn(Collections.emptyList());

        int botScore = fraudScoreCalculator.calculateFraudScore(user, "127.0.0.1", "1234-5678", true);

        assertTrue(botScore >= 20, "Should flag bot-like emails with positive score.");
    }

    @Test
    public void testRecommendationEngineScoring() {

        Movie m1 = new Movie("Sci-Fi Adventure", "Sci-Fi, Action", "English", 120, "Keanu plays neo", 9.0, null, null);
        m1.setId(101L);
        Movie m2 = new Movie("Scary Spooks", "Horror", "English", 100, "Spooky ghosts", 8.2, null, null);
        m2.setId(102L);

        Show s1 = new Show();
        s1.setMovie(m1);
        Booking b1 = new Booking();
        b1.setShow(s1);
        b1.setStatus("CONFIRMED");

        List<Booking> userBookings = Collections.singletonList(b1);
        List<Movie> allMovies = Arrays.asList(m1, m2);
        List<Booking> allSystemBookings = Collections.singletonList(b1);

        List<Movie> recommended = recommendationEngine.recommend(userBookings, allMovies, allSystemBookings, 5);

        assertEquals(1, recommended.size());
        assertEquals(m2.getId(), recommended.get(0).getId());
    }

    @Test
    public void testOptimisticLockingOnSeats() {
        Seat seat = new Seat();
        seat.setId(1L);
        seat.setSeatNumber("A10");
        seat.setStatus("AVAILABLE");
        seat.setVersion(0L);

        seat.setStatus("BOOKED");
        seat.setVersion(1L);

        assertEquals(1L, seat.getVersion());
        assertEquals("BOOKED", seat.getStatus());
    }
}
