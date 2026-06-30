package com.movie.booking.ai;

import com.movie.booking.entity.User;
import com.movie.booking.entity.UserStatus;
import com.movie.booking.entity.FraudLog;
import com.movie.booking.repository.FraudLogRepository;
import com.movie.booking.repository.UserRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class FraudDetector {

    private final FraudScoreCalculator fraudScoreCalculator;
    private final FraudLogRepository fraudLogRepository;
    private final UserRepository userRepository;

    public FraudDetector(FraudScoreCalculator fraudScoreCalculator,
                         FraudLogRepository fraudLogRepository,
                         UserRepository userRepository) {
        this.fraudScoreCalculator = fraudScoreCalculator;
        this.fraudLogRepository = fraudLogRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public boolean checkBookingActivity(User user, String ipAddress, String cardNumber) {

        int score = fraudScoreCalculator.calculateFraudScore(user, ipAddress, cardNumber, true);

        if (score >= 61) {

            logSuspiciousActivity(user, "BANNED: Fraud Score of " + score + " exceeded blocking limit (61+)", ipAddress);
            user.setStatus(UserStatus.BANNED);
            userRepository.save(user);
            return true;
        } else if (score >= 31) {

            logSuspiciousActivity(user, "SUSPICIOUS: Fraud Score of " + score + " detected (31-60 range)", ipAddress);
            return false;
        }

        return false;
    }

    private void logSuspiciousActivity(User user, String reason, String ipAddress) {
        FraudLog log = new FraudLog(user, reason, ipAddress);
        fraudLogRepository.save(log);
    }
}
