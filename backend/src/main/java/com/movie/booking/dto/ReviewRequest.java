package com.movie.booking.dto;

public class ReviewRequest {
    private Long movieId;
    private String reviewText;
    private Double rating;

    public ReviewRequest() {}

    public ReviewRequest(Long movieId, String reviewText, Double rating) {
        this.movieId = movieId;
        this.reviewText = reviewText;
        this.rating = rating;
    }

    public Long getMovieId() { return movieId; }
    public void setMovieId(Long movieId) { this.movieId = movieId; }

    public String getReviewText() { return reviewText; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
}
