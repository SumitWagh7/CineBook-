package com.movie.booking.service.impl;

import com.movie.booking.ai.DemandPredictor;
import com.movie.booking.entity.Booking;
import com.movie.booking.entity.Seat;
import com.movie.booking.entity.Show;
import com.movie.booking.repository.BookingRepository;
import com.movie.booking.repository.SeatRepository;
import com.movie.booking.service.PricingService;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PricingServiceImpl implements PricingService {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;
    private final DemandPredictor demandPredictor;

    public PricingServiceImpl(SeatRepository seatRepository,
                              BookingRepository bookingRepository,
                              DemandPredictor demandPredictor) {
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
        this.demandPredictor = demandPredictor;
    }

    @Override
    public double calculateDynamicPrice(Show show) {
        double basePrice = show.getPrice();

        double demandFactor = 1.0;
        try {
            List<Booking> allBookings = bookingRepository.findAll();
            DemandPredictor.PredictionResult prediction = demandPredictor.predictShowDemand(show, allBookings);
            double expectedOccupancy = prediction.getExpectedOccupancyRate();

            if (expectedOccupancy > 0.75) {
                demandFactor = 1.20;
            } else if (expectedOccupancy < 0.30) {
                demandFactor = 0.90;
            }
        } catch (Exception e) {

        }

        double occupancyFactor = 1.0;
        List<Seat> showSeats = seatRepository.findByShowId(show.getId());
        if (showSeats != null && !showSeats.isEmpty()) {
            long nonAvailableCount = showSeats.stream()
                    .filter(s -> !"AVAILABLE".equalsIgnoreCase(s.getStatus()))
                    .count();
            double currentOccupancy = (double) nonAvailableCount / showSeats.size();

            if (currentOccupancy > 0.80) {
                occupancyFactor = 1.30;
            } else if (currentOccupancy > 0.50) {
                occupancyFactor = 1.15;
            }
        }

        double weekendMultiplier = 1.0;
        DayOfWeek day = show.getShowTime().getDayOfWeek();
        if (day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            weekendMultiplier = 1.20;
        }

        double holidayMultiplier = 1.0;
        int month = show.getShowTime().getMonthValue();
        int dayOfMonth = show.getShowTime().getDayOfMonth();

        if (month == 12 && dayOfMonth >= 24) {
            holidayMultiplier = 1.15;
        } else if (month == 7) {
            holidayMultiplier = 1.10;
        }

        double finalPrice = basePrice * demandFactor * occupancyFactor * weekendMultiplier * holidayMultiplier;

        return Math.round(finalPrice * 100.0) / 100.0;
    }
}
