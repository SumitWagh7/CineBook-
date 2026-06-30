package com.movie.booking.scheduler;

import com.movie.booking.entity.Seat;
import com.movie.booking.repository.SeatRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Component
@EnableScheduling
public class ReservationReleaseScheduler {

    private final SeatRepository seatRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public ReservationReleaseScheduler(SeatRepository seatRepository,
                                       SimpMessagingTemplate messagingTemplate) {
        this.seatRepository = seatRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Scheduled(fixedRate = 30000)
    @Transactional
    public void releaseExpiredReservations() {

        List<Seat> allSeats = seatRepository.findAll();
        List<Seat> expiredSeats = new ArrayList<>();
        Set<Long> showIdsToNotify = new HashSet<>();

        LocalDateTime now = LocalDateTime.now();

        for (Seat seat : allSeats) {
            if ("RESERVED".equalsIgnoreCase(seat.getStatus()) &&
                seat.getReservationExpiry() != null &&
                seat.getReservationExpiry().isBefore(now)) {

                seat.setStatus("AVAILABLE");
                seat.setReservedByUser(null);
                seat.setReservationExpiry(null);
                expiredSeats.add(seat);

                showIdsToNotify.add(seat.getShow().getId());
            }
        }

        if (!expiredSeats.isEmpty()) {
            seatRepository.saveAll(expiredSeats);
            System.out.println("Released " + expiredSeats.size() + " expired seat reservations.");

            for (Long showId : showIdsToNotify) {
                try {
                    List<Seat> updatedShowSeats = seatRepository.findByShowId(showId);
                    messagingTemplate.convertAndSend("/topic/seats/" + showId, updatedShowSeats);
                } catch (Exception e) {
                    System.err.println("Failed to broadcast released seat hold updates: " + e.getMessage());
                }
            }
        }
    }
}
