package com.movie.booking.service.impl;

import com.movie.booking.ai.SentimentAnalyzer;
import com.movie.booking.dto.ReviewRequest;
import com.movie.booking.entity.Movie;
import com.movie.booking.entity.Review;
import com.movie.booking.entity.User;
import com.movie.booking.repository.MovieRepository;
import com.movie.booking.repository.ReviewRepository;
import com.movie.booking.service.ReviewService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final SentimentAnalyzer sentimentAnalyzer;

    public ReviewServiceImpl(ReviewRepository reviewRepository,
                             MovieRepository movieRepository,
                             SentimentAnalyzer sentimentAnalyzer) {
        this.reviewRepository = reviewRepository;
        this.movieRepository = movieRepository;
        this.sentimentAnalyzer = sentimentAnalyzer;
    }

    @Override
    public List<Review> getReviewsByMovie(Long movieId) {
        return reviewRepository.findByMovieId(movieId);
    }

    @Override
    @Transactional
    public Review addReview(User user, ReviewRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        double sentimentScore = sentimentAnalyzer.analyze(request.getReviewText());

        Review review = new Review(
                user,
                movie,
                request.getReviewText(),
                request.getRating(),
                sentimentScore
        );

        Review savedReview = reviewRepository.save(review);

        List<Review> movieReviews = reviewRepository.findByMovieId(movie.getId());
        double sum = 0.0;
        for (Review r : movieReviews) {
            sum += r.getRating();
        }
        double avgRating = sum / movieReviews.size();

        avgRating = Math.round(avgRating * 10.0) / 10.0;

        movie.setRating(avgRating);
        movieRepository.save(movie);

        return savedReview;
    }
}
