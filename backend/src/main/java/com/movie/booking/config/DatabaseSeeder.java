package com.movie.booking.config;

import com.movie.booking.entity.User;
import com.movie.booking.entity.UserStatus;
import com.movie.booking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;
import java.util.Optional;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public DatabaseSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {

        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
            System.out.println("Created local upload posters directory at: " + uploadDir);
        }

        Optional<User> adminOpt = userRepository.findByEmail("admin@cinema.com");
        if (adminOpt.isEmpty()) {
            System.out.println("Admin account missing. Restoring default admin account...");
            String defaultHashedPassword = passwordEncoder.encode("password123");
            User admin = new User("System Admin", "admin@cinema.com", defaultHashedPassword, "ADMIN", UserStatus.ACTIVE);
            userRepository.save(admin);
        } else {

            User admin = adminOpt.get();
            boolean changed = false;
            if (admin.getStatus() != UserStatus.ACTIVE) {
                admin.setStatus(UserStatus.ACTIVE);
                changed = true;
            }
            if (!"ADMIN".equals(admin.getRole())) {
                admin.setRole("ADMIN");
                changed = true;
            }
            if (changed) {
                System.out.println("Admin privileges/status modified. Restoring admin to ACTIVE status...");
                userRepository.save(admin);
            }
        }

        if (userRepository.count() <= 1) {
            System.out.println("Seeding default customer account...");
            String defaultHashedPassword = passwordEncoder.encode("password123");
            User customer = new User("John Doe", "user@cinema.com", defaultHashedPassword, "USER", UserStatus.ACTIVE);
            userRepository.save(customer);
        }

        System.out.println("Skipped movie and theater seeding as requested. Only default admin/customer seeded.");
    }
}
