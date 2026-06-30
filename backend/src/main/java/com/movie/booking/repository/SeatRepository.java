package com.movie.booking.repository;

import com.movie.booking.entity.Seat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {
    List<Seat> findByShowId(Long showId);
    Optional<Seat> findByShowIdAndSeatNumber(Long showId, String seatNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.show.id = :showId AND s.seatNumber = :seatNumber")
    Optional<Seat> findByShowIdAndSeatNumberForUpdate(@Param("showId") Long showId, @Param("seatNumber") String seatNumber);

    List<Seat> findByShowIdAndStatus(Long showId, String status);
    List<Seat> findByBookingId(Long bookingId);
}
