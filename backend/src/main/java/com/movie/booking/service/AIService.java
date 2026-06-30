package com.movie.booking.service;

import com.movie.booking.ai.DemandPredictor;
import com.movie.booking.entity.Movie;
import com.movie.booking.entity.User;

import java.util.List;

public interface AIService {
    List<Movie> getRecommendations(User user);
    String getChatbotResponse(User user, String userMessage);
    DemandPredictor.PredictionResult predictShowDemand(Long showId);
}
