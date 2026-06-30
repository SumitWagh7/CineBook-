package com.movie.booking.controller;

import com.movie.booking.dto.AuthRequest;
import com.movie.booking.dto.AuthResponse;
import com.movie.booking.dto.RegisterRequest;
import com.movie.booking.entity.User;
import com.movie.booking.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            User user = authService.register(request);
            return ResponseEntity.ok(Map.of(
                "message", "Verification required. Please check your verification code.",
                "userId", user.getId(),
                "email", user.getEmail()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody Map<String, String> payload) {
        try {
            String email = payload.get("email");
            String otp = payload.get("otp");
            if (email == null || otp == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email and otp are required."));
            }
            authService.verifyUser(email, otp);
            return ResponseEntity.ok(Map.of("message", "User verified successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<?> resendOtp(@RequestBody Map<String, String> payload) {
        try {
            String email = payload.get("email");
            if (email == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email is required."));
            }
            authService.resendOtp(email);
            return ResponseEntity.ok(Map.of("message", "A new verification code has been generated."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (com.movie.booking.exception.AccountNotVerifiedException e) {
            throw e;
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid email or password."));
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> payload) {
        try {
            String email = payload.get("email");
            String newPassword = payload.get("newPassword");
            if (email == null || newPassword == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email and newPassword are required."));
            }
            authService.resetPassword(email, newPassword);
            return ResponseEntity.ok(Map.of("message", "Password reset successfully."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
