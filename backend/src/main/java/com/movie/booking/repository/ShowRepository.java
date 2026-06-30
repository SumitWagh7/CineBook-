package com.movie.booking.repository;

import com.movie.booking.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieId(Long movieId);
    List<Show> findByMovieIdAndShowTimeAfter(Long movieId, LocalDateTime showTime);
    List<Show> findByShowTimeAfter(LocalDateTime showTime);
}
