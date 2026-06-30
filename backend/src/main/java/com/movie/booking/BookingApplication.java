package com.movie.booking;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.io.File;

@SpringBootApplication
public class BookingApplication {

    @Value("${app.upload.dir}")
    private String uploadDir;

    public static void main(String[] args) {
        SpringApplication.run(BookingApplication.class, args);
    }

    @Bean
    public CommandLineRunner init() {
        return args -> {
            File uploadDirectory = new File(uploadDir);
            if (!uploadDirectory.exists()) {
                boolean created = uploadDirectory.mkdirs();
                if (created) {
                    System.out.println("Created local upload posters directory at: " + uploadDir);
                } else {
                    System.err.println("Failed to create upload posters directory at: " + uploadDir);
                }
            } else {
                System.out.println("Local upload posters directory already exists at: " + uploadDir);
            }
        };
    }
}
