package com.movie.booking.ai;

import com.movie.booking.entity.User;
import com.movie.booking.repository.BookingRepository;
import com.movie.booking.repository.FraudLogRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class FraudScoreCalculator {

    private final BookingRepository bookingRepository;
    private final FraudLogRepository fraudLogRepository;

    public FraudScoreCalculator(BookingRepository bookingRepository,
                                FraudLogRepository fraudLogRepository) {
        this.bookingRepository = bookingRepository;
        this.fraudLogRepository = fraudLogRepository;
    }

    public int calculateFraudScore(User user, String ipAddress, String cardNumber, boolean paymentSuccess) {
        int score = 0;

        LocalDateTime twoMinutesAgo = LocalDateTime.now().minusMinutes(2);
        long recentBookingsCount = bookingRepository.countByUserIdAndBookingTimeAfter(user.getId(), twoMinutesAgo);
        if (recentBookingsCount >= 3) {
            score += 30;
        }

        if (!paymentSuccess || (cardNumber != null && (cardNumber.contains("0000") || cardNumber.startsWith("9999")))) {
            score += 25;
        }

        if (ipAddress != null && fraudLogRepository.findAll().stream()
                .anyMatch(log -> ipAddress.equals(log.getIpAddress()) && !user.getId().equals(log.getUser().getId()))) {
            score += 20;
        }

        long cancellationCount = bookingRepository.findByUserIdOrderByBookingTimeDesc(user.getId()).stream()
                .filter(b -> "CANCELLED".equalsIgnoreCase(b.getStatus()))
                .count();
        if (cancellationCount >= 2) {
            score += 15;
        }

        if (user.getName().toLowerCase().contains("bot") || user.getEmail().toLowerCase().contains("bot")) {
            score += 20;
        }

        return score;
    }
}
