package com.movie.booking.repository;

import com.movie.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByBookingTimeDesc(Long userId);
    List<Booking> findByShowId(Long showId);
    List<Booking> findByStatus(String status);
    List<Booking> findByBookingTimeAfter(LocalDateTime dateTime);
    long countByUserIdAndBookingTimeAfter(Long userId, LocalDateTime dateTime);
}
