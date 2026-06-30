import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-movie-details',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './movie-details.component.html',
  styleUrls: ['./movie-details.component.css']
})
export class MovieDetailsComponent implements OnInit {
  movieId!: number;
  movie: any = null;
  shows: any[] = [];
  reviews: any[] = [];

  reviewText = '';
  rating = 10;

  isLoggedIn = false;
  successMessage = '';
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private apiService: ApiService
  ) {}

  ngOnInit(): void {
    this.isLoggedIn = !!localStorage.getItem('jwt_token');
    this.movieId = Number(this.route.snapshot.paramMap.get('id'));

    this.fetchMovieDetails();
    this.fetchMovieShows();
    this.fetchMovieReviews();
  }

  fetchMovieDetails(): void {
    this.apiService.getMovie(this.movieId).subscribe({
      next: (res) => this.movie = res,
      error: (err) => console.error('Error fetching movie details', err)
    });
  }

  fetchMovieShows(): void {
    this.apiService.getShowsByMovie(this.movieId).subscribe({
      next: (res) => this.shows = res,
      error: (err) => console.error('Error fetching movie shows', err)
    });
  }

  fetchMovieReviews(): void {
    this.apiService.getReviewsByMovie(this.movieId).subscribe({
      next: (res) => this.reviews = res,
      error: (err) => console.error('Error fetching movie reviews', err)
    });
  }

  submitReview(): void {
    if (!this.reviewText.trim()) return;
    this.errorMessage = '';
    this.successMessage = '';

    const payload = {
      movieId: this.movieId,
      reviewText: this.reviewText,
      rating: this.rating
    };

    this.apiService.addReview(payload).subscribe({
      next: () => {
        this.successMessage = 'Thank you for your feedback! Review added and sentiment analyzed.';
        this.reviewText = '';
        this.rating = 10;

        this.fetchMovieDetails();
        this.fetchMovieReviews();
      },
      error: (err) => {
        this.errorMessage = err.error?.error || 'Failed to submit review.';
      }
    });
  }

  getSentimentLabel(score: number): string {
    if (score > 0.35) return 'POSITIVE';
    if (score < -0.35) return 'NEGATIVE';
    return 'NEUTRAL';
  }

  getSentimentClass(score: number): string {
    const label = this.getSentimentLabel(score);
    if (label === 'POSITIVE') return 'badge-sentiment-pos';
    if (label === 'NEGATIVE') return 'badge-sentiment-neg';
    return 'badge-sentiment-neu';
  }
}
