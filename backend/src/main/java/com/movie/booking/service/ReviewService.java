package com.movie.booking.service;

import com.movie.booking.dto.ReviewRequest;
import com.movie.booking.entity.Review;
import com.movie.booking.entity.User;

import java.util.List;

public interface ReviewService {
    List<Review> getReviewsByMovie(Long movieId);
    Review addReview(User user, ReviewRequest request);
}
