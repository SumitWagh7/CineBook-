package com.movie.booking.service.impl;

import com.movie.booking.ai.ChatbotAssistant;
import com.movie.booking.ai.DemandPredictor;
import com.movie.booking.ai.RecommendationEngine;
import com.movie.booking.entity.Booking;
import com.movie.booking.entity.Movie;
import com.movie.booking.entity.Show;
import com.movie.booking.entity.Theater;
import com.movie.booking.entity.User;
import com.movie.booking.repository.BookingRepository;
import com.movie.booking.repository.MovieRepository;
import com.movie.booking.repository.ShowRepository;
import com.movie.booking.repository.TheaterRepository;
import com.movie.booking.service.AIService;
import com.movie.booking.service.LLMService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AIServiceImpl implements AIService {

    private final RecommendationEngine recommendationEngine;
    private final ChatbotAssistant chatbotAssistant;
    private final DemandPredictor demandPredictor;
    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final TheaterRepository theaterRepository;
    private final LLMService llmService;

    public AIServiceImpl(RecommendationEngine recommendationEngine,
                          ChatbotAssistant chatbotAssistant,
                          DemandPredictor demandPredictor,
                          BookingRepository bookingRepository,
                          MovieRepository movieRepository,
                          ShowRepository showRepository,
                          TheaterRepository theaterRepository,
                          LLMService llmService) {
        this.recommendationEngine = recommendationEngine;
        this.chatbotAssistant = chatbotAssistant;
        this.demandPredictor = demandPredictor;
        this.bookingRepository = bookingRepository;
        this.movieRepository = movieRepository;
        this.showRepository = showRepository;
        this.theaterRepository = theaterRepository;
        this.llmService = llmService;
    }

    @Override
    public List<Movie> getRecommendations(User user) {
        List<Booking> userBookings = bookingRepository.findByUserIdOrderByBookingTimeDesc(user.getId());
        List<Movie> allMovies = movieRepository.findAll();
        List<Booking> allSystemBookings = bookingRepository.findAll();

        return recommendationEngine.recommend(userBookings, allMovies, allSystemBookings, 5);
    }

    @Override
    public String getChatbotResponse(User user, String userMessage) {
        List<Movie> recommendations = getRecommendations(user);

        List<Movie> movies = movieRepository.findAll();
        List<Theater> theaters = theaterRepository.findAll();

        String moviesContext = movies.stream()
                .map(m -> String.format("'%s' (Genre: %s, Rating: %.1f)", m.getTitle(), m.getGenre(), m.getRating()))
                .collect(Collectors.joining(", "));

        String theatersContext = theaters.stream()
                .map(t -> String.format("'%s' at %s", t.getName(), t.getLocation()))
                .collect(Collectors.joining(", "));

        String recommendationTitles = recommendations.stream()
                .map(Movie::getTitle)
                .collect(Collectors.joining(", "));

        String systemContext = String.format(
                "You are the AI Cinema Booking Assistant. Help the user book tickets, find showtimes, check ticket costs, and suggest movies. " +
                "Active movies playing now: [%s]. Active theaters: [%s]. " +
                "Personalized recommendations for this user: [%s]. " +
                "Cancellation rules: Cancel bookings via history screen up to 2 hours before showtime for a full refund. " +
                "Pricing is calculated dynamically using AI indicators based on occupancy and weekends. " +
                "Respond in a helpful, conversational manner. Keep replies under 3-4 sentences.",
                moviesContext,
                theatersContext,
                recommendationTitles
        );

        String response = llmService.getLLMResponse(userMessage, systemContext);
        if (response != null && !response.trim().isEmpty()) {
            return response;
        }

        return chatbotAssistant.respond(userMessage, recommendations);
    }

    @Override
    public DemandPredictor.PredictionResult predictShowDemand(Long showId) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new RuntimeException("Show not found"));
        List<Booking> allBookings = bookingRepository.findAll();
        return demandPredictor.predictShowDemand(show, allBookings);
    }
}
