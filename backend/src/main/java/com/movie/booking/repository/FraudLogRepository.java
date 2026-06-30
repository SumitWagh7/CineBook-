package com.movie.booking.repository;

import com.movie.booking.entity.FraudLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FraudLogRepository extends JpaRepository<FraudLog, Long> {
    List<FraudLog> findByUserId(Long userId);
    List<FraudLog> findAllByOrderByTimestampDesc();
}
