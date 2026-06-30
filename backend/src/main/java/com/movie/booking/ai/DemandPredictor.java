package com.movie.booking.ai;

import com.movie.booking.entity.Booking;
import com.movie.booking.entity.Show;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

@Component
public class DemandPredictor {

    public static class PredictionResult {
        private final double expectedOccupancyRate;
        private final int expectedSeatsSold;
        private final double projectedRevenue;
        private final String demandLevel;

        public PredictionResult(double expectedOccupancyRate, int totalSeats, double price) {
            this.expectedOccupancyRate = Math.max(0.1, Math.min(1.0, expectedOccupancyRate));
            this.expectedSeatsSold = (int) Math.round(this.expectedOccupancyRate * totalSeats);
            this.projectedRevenue = this.expectedSeatsSold * price;

            if (this.expectedOccupancyRate > 0.75) {
                this.demandLevel = "HIGH";
            } else if (this.expectedOccupancyRate > 0.4) {
                this.demandLevel = "MEDIUM";
            } else {
                this.demandLevel = "LOW";
            }
        }

        public double getExpectedOccupancyRate() { return expectedOccupancyRate; }
        public int getExpectedSeatsSold() { return expectedSeatsSold; }
        public double getProjectedRevenue() { return projectedRevenue; }
        public String getDemandLevel() { return demandLevel; }
    }

    public PredictionResult predictShowDemand(Show show, List<Booking> history) {
        int totalSeats = show.getScreen().getTotalSeats();
        double price = show.getPrice();

        if (history == null || history.isEmpty()) {
            return new PredictionResult(0.50, totalSeats, price);
        }

        Map<Long, Integer> bookingsPerShow = new HashMap<>();
        for (Booking booking : history) {
            if ("CONFIRMED".equalsIgnoreCase(booking.getStatus())) {
                bookingsPerShow.put(booking.getShow().getId(), bookingsPerShow.getOrDefault(booking.getShow().getId(), 0) + 1);
            }
        }

        List<double[]> xList = new ArrayList<>();
        List<Double> yList = new ArrayList<>();

        for (Booking booking : history) {
            Show histShow = booking.getShow();
            int sold = bookingsPerShow.getOrDefault(histShow.getId(), 0);
            int capacity = histShow.getScreen().getTotalSeats();
            double occupancy = (double) sold / capacity;

            double isWeekend = isWeekend(histShow.getShowTime()) ? 1.0 : 0.0;
            double isHoliday = isHoliday(histShow.getShowTime()) ? 1.0 : 0.0;
            double actorPop = getActorPopularity(histShow.getMovie());
            double genreMatch = histShow.getMovie().getGenre().toLowerCase().contains("action") ||
                               histShow.getMovie().getGenre().toLowerCase().contains("sci-fi") ? 1.0 : 0.4;

            xList.add(new double[]{isWeekend, isHoliday, actorPop, genreMatch});
            yList.add(occupancy);
        }

        double[] weights = new double[4];
        double bias = 0.25;
        double learningRate = 0.005;
        int epochs = 800;

        for (int epoch = 0; epoch < epochs; epoch++) {
            for (int i = 0; i < xList.size(); i++) {
                double[] x = xList.get(i);
                double y = yList.get(i);

                double prediction = bias;
                for (int j = 0; j < weights.length; j++) {
                    prediction += weights[j] * x[j];
                }

                double error = prediction - y;
                bias -= learningRate * error;
                for (int j = 0; j < weights.length; j++) {
                    weights[j] -= learningRate * error * x[j];
                }
            }
        }

        double targetWeekend = isWeekend(show.getShowTime()) ? 1.0 : 0.0;
        double targetHoliday = isHoliday(show.getShowTime()) ? 1.0 : 0.0;
        double targetActorPop = getActorPopularity(show.getMovie());
        double targetGenreMatch = show.getMovie().getGenre().toLowerCase().contains("action") ||
                                 show.getMovie().getGenre().toLowerCase().contains("sci-fi") ? 1.0 : 0.4;

        double predictedOccupancy = bias + (weights[0] * targetWeekend) +
                                           (weights[1] * targetHoliday) +
                                           (weights[2] * targetActorPop) +
                                           (weights[3] * targetGenreMatch);

        return new PredictionResult(predictedOccupancy, totalSeats, price);
    }

    private boolean isWeekend(LocalDateTime dateTime) {
        int day = dateTime.getDayOfWeek().getValue();
        return day >= 5;
    }

    private boolean isHoliday(LocalDateTime dateTime) {
        int month = dateTime.getMonthValue();
        int day = dateTime.getDayOfMonth();
        return (month == 12 && day >= 24) || (month == 7) || (month == 1 && day == 1);
    }

    private double getActorPopularity(com.movie.booking.entity.Movie movie) {
        String desc = movie.getDescription() != null ? movie.getDescription().toLowerCase() : "";

        if (desc.contains("keanu") || desc.contains("joker") || desc.contains("batman") || desc.contains("dicaprio")) {
            return 0.90;
        }
        return 0.50;
    }
}
