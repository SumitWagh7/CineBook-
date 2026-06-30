package com.movie.booking.ai;

import com.movie.booking.entity.Booking;
import com.movie.booking.entity.Movie;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class RecommendationEngine {

    public List<Movie> recommend(List<Booking> userBookings, List<Movie> allMovies, List<Booking> allSystemBookings, int limit) {
        if (allMovies == null || allMovies.isEmpty()) {
            return Collections.emptyList();
        }

        if (userBookings == null || userBookings.isEmpty()) {
            return allMovies.stream()
                    .sorted((m1, m2) -> Double.compare(m2.getRating(), m1.getRating()))
                    .limit(limit)
                    .collect(Collectors.toList());
        }

        Map<String, Integer> userGenreFrequency = new HashMap<>();
        int userBookedCount = 0;
        Set<Long> watchedMovieIds = new HashSet<>();

        for (Booking booking : userBookings) {
            Movie movie = booking.getShow().getMovie();
            if (movie == null) continue;

            userBookedCount++;
            watchedMovieIds.add(movie.getId());
            String[] genres = movie.getGenre().split(",");
            for (String g : genres) {
                String cleanG = g.trim().toLowerCase();
                userGenreFrequency.put(cleanG, userGenreFrequency.getOrDefault(cleanG, 0) + 1);
            }
        }

        Map<Long, Long> systemBookingsCount = new HashMap<>();
        long totalSystemBookings = allSystemBookings != null ? allSystemBookings.size() : 0;
        if (allSystemBookings != null) {
            for (Booking booking : allSystemBookings) {
                Movie movie = booking.getShow().getMovie();
                if (movie != null) {
                    systemBookingsCount.put(movie.getId(), systemBookingsCount.getOrDefault(movie.getId(), 0L) + 1);
                }
            }
        }

        Map<Movie, Double> movieScores = new HashMap<>();
        for (Movie movie : allMovies) {
            if (watchedMovieIds.contains(movie.getId())) {
                continue;
            }

            double genreSimilarity = 0.0;
            String[] genres = movie.getGenre().split(",");
            for (String g : genres) {
                String cleanG = g.trim().toLowerCase();
                if (userGenreFrequency.containsKey(cleanG)) {
                    genreSimilarity += (double) userGenreFrequency.get(cleanG) / userGenreFrequency.size();
                }
            }
            genreSimilarity = Math.min(1.0, genreSimilarity);

            double historyWeight = 0.0;
            for (String g : genres) {
                String cleanG = g.trim().toLowerCase();
                if (userGenreFrequency.containsKey(cleanG) && userBookedCount > 0) {
                    historyWeight += (double) userGenreFrequency.get(cleanG) / userBookedCount;
                }
            }
            historyWeight = Math.min(1.0, historyWeight);

            double trendingScore = 0.0;
            if (totalSystemBookings > 0) {
                long bookingsOfThisMovie = systemBookingsCount.getOrDefault(movie.getId(), 0L);
                trendingScore = (double) bookingsOfThisMovie / totalSystemBookings;
            }

            double ratingScore = movie.getRating() / 10.0;

            double finalScore = (0.40 * genreSimilarity) +
                               (0.25 * historyWeight) +
                               (0.20 * trendingScore) +
                               (0.15 * ratingScore);

            movieScores.put(movie, finalScore);
        }

        if (movieScores.isEmpty()) {
            return allMovies.stream()
                    .sorted((m1, m2) -> Double.compare(m2.getRating(), m1.getRating()))
                    .limit(limit)
                    .collect(Collectors.toList());
        }

        return movieScores.entrySet().stream()
                .sorted((e1, e2) -> Double.compare(e2.getValue(), e1.getValue()))
                .map(Map.Entry::getKey)
                .limit(limit)
                .collect(Collectors.toList());
    }
}
