package com.movie.booking.ai;

import com.movie.booking.entity.Movie;
import com.movie.booking.entity.Show;
import com.movie.booking.repository.MovieRepository;
import com.movie.booking.repository.ShowRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ChatbotAssistant {

    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final RecommendationEngine recommendationEngine;

    public ChatbotAssistant(MovieRepository movieRepository,
                            ShowRepository showRepository,
                            RecommendationEngine recommendationEngine) {
        this.movieRepository = movieRepository;
        this.showRepository = showRepository;
        this.recommendationEngine = recommendationEngine;
    }

    public String respond(String query, List<Movie> recommendedMovies) {
        if (query == null || query.trim().isEmpty()) {
            return "Hello! How can I assist you today? You can ask me about available movies, ticket prices, show times, or movie suggestions!";
        }

        String lowerQuery = query.toLowerCase();

        if (lowerQuery.contains("hi") || lowerQuery.contains("hello") || lowerQuery.contains("hey") || lowerQuery.contains("greetings")) {
            return "Hello! Welcome to AI Movie Booking Chatbot! How can I help you book your tickets today?";
        }

        if (lowerQuery.contains("suggest") || lowerQuery.contains("recommend") || lowerQuery.contains("what should i watch") || lowerQuery.contains("best movie")) {
            if (recommendedMovies != null && !recommendedMovies.isEmpty()) {
                String movieTitles = recommendedMovies.stream()
                        .map(m -> m.getTitle() + " (" + m.getGenre() + " - Rating: " + m.getRating() + ")")
                        .collect(Collectors.joining(",\n- "));
                return "Based on your watch preferences, I highly recommend watching:\n- " + movieTitles + "\nWhich one would you like to book?";
            } else {
                List<Movie> movies = movieRepository.findAll();
                if (movies.isEmpty()) {
                    return "There are no movies currently available in theaters.";
                }
                String titles = movies.stream()
                        .limit(3)
                        .map(m -> m.getTitle() + " (" + m.getGenre() + ")")
                        .collect(Collectors.joining(",\n- "));
                return "Here are the top trending movies right now:\n- " + titles;
            }
        }

        if (lowerQuery.contains("show") || lowerQuery.contains("time") || lowerQuery.contains("schedule") || lowerQuery.contains("calendar")) {
            List<Show> activeShows = showRepository.findByShowTimeAfter(LocalDateTime.now());
            if (activeShows.isEmpty()) {
                return "We don't have any upcoming shows scheduled for today. Please check back later!";
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, hh:mm a");
            String schedule = activeShows.stream()
                    .limit(5)
                    .map(s -> s.getMovie().getTitle() + " at " + s.getScreen().getTheater().getName() + " (" + s.getShowTime().format(formatter) + ")")
                    .collect(Collectors.joining(",\n- "));
            return "Here are some of the upcoming shows today:\n- " + schedule + "\nSelect a show to choose your seats!";
        }

        if (lowerQuery.contains("price") || lowerQuery.contains("cost") || lowerQuery.contains("how much") || lowerQuery.contains("ticket price")) {
            List<Show> activeShows = showRepository.findByShowTimeAfter(LocalDateTime.now());
            if (activeShows.isEmpty()) {
                return "Ticket prices average around $12.00, but vary based on the screen (IMAX vs Dolby) and showtimes.";
            }
            String prices = activeShows.stream()
                    .limit(3)
                    .map(s -> s.getMovie().getTitle() + ": $" + String.format("%.2f", s.getPrice()))
                    .distinct()
                    .collect(Collectors.joining(",\n- "));
            return "Here is the pricing for some active shows:\n- " + prices + "\nWould you like me to guide you to the booking panel?";
        }

        if (lowerQuery.contains("book") || lowerQuery.contains("how to") || lowerQuery.contains("help") || lowerQuery.contains("cancel") || lowerQuery.contains("refund")) {
            return "Booking process is simple:\n" +
                    "1. Click a movie from the Home screen.\n" +
                    "2. Select a show time and theater.\n" +
                    "3. Click on the seat layout to choose your seats.\n" +
                    "4. Proceed to mock checkout and download your PDF Ticket with QR Code!\n\n" +
                    "*Note:* You can cancel any booking and receive a full refund up to 2 hours before the movie show time via your booking history tab.";
        }

        return "I'm not sure I fully understand that. You can ask me: 'suggest horror movies', 'when is Inception showing?', 'what is the ticket price for Matrix?', or 'how do I book seats?'";
    }
}
