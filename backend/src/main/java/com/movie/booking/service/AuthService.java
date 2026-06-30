package com.movie.booking.service;

import com.movie.booking.dto.AuthRequest;
import com.movie.booking.dto.AuthResponse;
import com.movie.booking.dto.RegisterRequest;
import com.movie.booking.entity.User;
import com.movie.booking.entity.UserStatus;
import com.movie.booking.exception.*;
import com.movie.booking.repository.UserRepository;
import com.movie.booking.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public User register(RegisterRequest request) {
        validateRegistration(request);

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email address is already in use.");
        }

        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

        User user = new User(
                request.getName().trim(),
                request.getEmail().trim(),
                passwordEncoder.encode(request.getPassword()),
                "USER",
                UserStatus.PENDING_VERIFICATION
        );
        user.setVerificationCodeHash(passwordEncoder.encode(otp));
        user.setVerificationExpiry(LocalDateTime.now().plusMinutes(10));
        user.setFailedOtpAttempts(0);
        user.setOtpLockoutUntil(null);

        try {
            java.nio.file.Path path = java.nio.file.Paths.get("d:/Movie Bookking project/backend/target/otp.txt");
            java.nio.file.Files.createDirectories(path.getParent());
            java.nio.file.Files.writeString(path, otp, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception e) {
        }

        return userRepository.save(user);
    }

    private void validateRegistration(RegisterRequest request) {
        if (request.getName() == null || request.getName().trim().length() < 3) {
            throw new IllegalArgumentException("Name must be at least 3 characters long.");
        }
        if (request.getEmail() == null || !request.getEmail().matches("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$")) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        String password = request.getPassword();
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must be at least 8 characters long.");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new IllegalArgumentException("Password must contain at least one uppercase letter.");
        }
        if (!password.matches(".*[a-z].*")) {
            throw new IllegalArgumentException("Password must contain at least one lowercase letter.");
        }
        if (!password.matches(".*[0-9].*")) {
            throw new IllegalArgumentException("Password must contain at least one number.");
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            throw new IllegalArgumentException("Password must contain at least one special character.");
        }
    }

    @Transactional
    public void verifyUser(String email, String otp) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        if (user.getStatus() != UserStatus.PENDING_VERIFICATION) {
            throw new RuntimeException("Account is already verified or not pending verification.");
        }

        if (user.getOtpLockoutUntil() != null) {
            if (LocalDateTime.now().isBefore(user.getOtpLockoutUntil())) {
                throw new TooManyAttemptsException("Verification locked. Please try again after 15 minutes.");
            } else {
                user.setOtpLockoutUntil(null);
                user.setFailedOtpAttempts(0);
            }
        }

        if (user.getVerificationExpiry() == null || LocalDateTime.now().isAfter(user.getVerificationExpiry())) {
            throw new OTPExpiredException("Verification code has expired. Please request a new one.");
        }

        if (!passwordEncoder.matches(otp, user.getVerificationCodeHash())) {
            int attempts = user.getFailedOtpAttempts() + 1;
            user.setFailedOtpAttempts(attempts);
            if (attempts >= 5) {
                user.setOtpLockoutUntil(LocalDateTime.now().plusMinutes(15));
                userRepository.save(user);
                throw new TooManyAttemptsException("Too many invalid attempts. Account verification locked for 15 minutes.");
            } else {
                userRepository.save(user);
                throw new InvalidOTPException("Invalid verification code. Attempts left: " + (5 - attempts));
            }
        }

        user.setStatus(UserStatus.ACTIVE);
        user.setVerificationCodeHash(null);
        user.setVerificationExpiry(null);
        user.setFailedOtpAttempts(0);
        user.setOtpLockoutUntil(null);
        userRepository.save(user);
    }

    @Transactional
    public void resendOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        if (user.getStatus() != UserStatus.PENDING_VERIFICATION) {
            throw new RuntimeException("Account is already verified or not pending verification.");
        }

        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);

        user.setVerificationCodeHash(passwordEncoder.encode(otp));
        user.setVerificationExpiry(LocalDateTime.now().plusMinutes(10));
        user.setFailedOtpAttempts(0);
        user.setOtpLockoutUntil(null);

        try {
            java.nio.file.Path path = java.nio.file.Paths.get("d:/Movie Bookking project/backend/target/otp.txt");
            java.nio.file.Files.createDirectories(path.getParent());
            java.nio.file.Files.writeString(path, otp, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception e) {
        }

        userRepository.save(user);
    }

    public AuthResponse login(AuthRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password."));

        if (user.getStatus() == UserStatus.PENDING_VERIFICATION) {
            throw new AccountNotVerifiedException("Account not verified");
        }
        if (user.getStatus() == UserStatus.BANNED) {
            throw new RuntimeException("User account is banned.");
        }
        if (user.getStatus() == UserStatus.DELETED) {
            throw new RuntimeException("User account was deleted.");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = tokenProvider.generateToken(authentication);

        return new AuthResponse(jwt, user.getName(), user.getEmail(), user.getRole());
    }

    @Transactional
    public boolean resetPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }
}
