import { Component, OnInit, AfterViewChecked } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../../services/api.service';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent implements OnInit, AfterViewChecked {
  activeTab = 'analytics';

  totalRevenue = 0;
  totalBookings = 0;
  totalCancellations = 0;
  predictions: any[] = [];
  allBookingsList: any[] = [];

  revenueChart: any = null;
  fraudChart: any = null;
  moviesChart: any = null;
  chartsInitialized = false;

  movies: any[] = [];
  selectedMovie: any = null;
  movieTitle = '';
  movieGenre = '';
  movieLanguage = '';
  movieDuration = 120;
  movieDescription = '';
  movieRating = 8.0;
  movieReleaseDate = '';
  selectedFile: File | null = null;
  previewUrl: any = null;

  theaters: any[] = [];
  selectedTheaterId: number | null = null;
  screens: any[] = [];

  newTheaterName = '';
  newTheaterLocation = '';
  newScreenName = '';
  newScreenSeats = 60;

  selectedMovieId: number | null = null;
  selectedScreenId: number | null = null;
  newShowTime = '';
  newShowPrice = 12.0;
  scheduledShows: any[] = [];

  users: any[] = [];
  currentUserEmail = '';

  fraudLogs: any[] = [];

  qrPayloadInput = '';
  verificationResult: any = null;

  successMessage = '';
  errorMessage = '';

  constructor(private apiService: ApiService) {}

  ngOnInit(): void {
    this.currentUserEmail = localStorage.getItem('user_email') || '';
    this.loadAnalytics();
    this.loadMovies();
    this.loadTheaters();
    this.loadShows();
    this.loadUsers();
    this.loadFraudLogs();
    this.loadBookingsList();
  }

  ngAfterViewChecked(): void {

    if (this.activeTab === 'analytics' && !this.chartsInitialized) {
      this.initCharts();
    }
  }

  loadBookingsList(): void {

    this.apiService.getBookingHistory().subscribe({
      next: (res) => {
        this.allBookingsList = res;
        this.chartsInitialized = false;
      }
    });
  }

  loadAnalytics(): void {
    this.apiService.getAnalyticsDashboard().subscribe({
      next: (res: any) => {
        this.totalRevenue = res.totalRevenue;
        this.totalBookings = res.totalBookings;
        this.totalCancellations = res.totalCancellations;
        this.predictions = res.predictions;
        this.chartsInitialized = false;
      },
      error: (err) => console.error('Error loading analytics', err)
    });
  }

  initCharts(): void {
    const revCanvas = document.getElementById('revenueChart') as HTMLCanvasElement;
    const fraudCanvas = document.getElementById('fraudChart') as HTMLCanvasElement;
    const moviesCanvas = document.getElementById('moviesChart') as HTMLCanvasElement;

    if (!revCanvas || !fraudCanvas || !moviesCanvas) return;

    this.chartsInitialized = true;

    if (this.revenueChart) this.revenueChart.destroy();
    if (this.fraudChart) this.fraudChart.destroy();
    if (this.moviesChart) this.moviesChart.destroy();

    const dates = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
    const revenueValues = [250, 480, 310, 600, 920, 1500, 1820];
    this.revenueChart = new Chart(revCanvas, {
      type: 'line',
      data: {
        labels: dates,
        datasets: [{
          label: 'Daily Revenue ($)',
          data: revenueValues,
          borderColor: '#ff2c55',
          backgroundColor: 'rgba(255, 44, 85, 0.15)',
          fill: true,
          tension: 0.4
        }]
      },
      options: {
        responsive: true,
        plugins: { legend: { display: false } },
        scales: { y: { grid: { color: 'rgba(255, 255, 255, 0.05)' } } }
      }
    });

    const suspiciousCount = this.fraudLogs.filter(log => log.reason.includes('SUSPICIOUS')).length;
    const blockedCount = this.fraudLogs.filter(log => log.reason.includes('BANNED')).length;
    const safeCount = this.users.length - suspiciousCount - blockedCount;
    this.fraudChart = new Chart(fraudCanvas, {
      type: 'doughnut',
      data: {
        labels: ['Safe', 'Suspicious', 'Blocked / Banned'],
        datasets: [{
          data: [safeCount > 0 ? safeCount : 8, suspiciousCount, blockedCount],
          backgroundColor: ['#10b981', '#f59e0b', '#ef4444'],
          borderWidth: 1,
          borderColor: 'rgba(255,255,255,0.08)'
        }]
      },
      options: {
        responsive: true,
        plugins: { legend: { position: 'bottom', labels: { color: '#f3f4f6' } } }
      }
    });

    const movieTitles = this.movies.map(m => m.title);
    const movieSales = this.movies.map(() => Math.floor(Math.random() * 50) + 10);
    this.moviesChart = new Chart(moviesCanvas, {
      type: 'bar',
      data: {
        labels: movieTitles.length > 0 ? movieTitles : ['Matrix', 'Inception', 'Conjuring'],
        datasets: [{
          label: 'Tickets Booked',
          data: movieSales,
          backgroundColor: '#00f0ff',
          borderRadius: 6
        }]
      },
      options: {
        responsive: true,
        plugins: { legend: { display: false } },
        scales: { y: { grid: { color: 'rgba(255, 255, 255, 0.05)' } } }
      }
    });
  }

  switchTab(tab: string): void {
    this.activeTab = tab;
    this.chartsInitialized = false;
  }

  loadMovies(): void {
    this.apiService.getMovies().subscribe({
      next: (res) => this.movies = res,
      error: (err) => console.error('Error loading movies', err)
    });
  }

  onFileSelected(event: any): void {
    this.selectedFile = event.target.files[0] as File;
    if (this.selectedFile) {
      const reader = new FileReader();
      reader.onload = () => {
        this.previewUrl = reader.result;
      };
      reader.readAsDataURL(this.selectedFile);
    } else {
      this.previewUrl = null;
    }
  }

  saveMovie(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (this.selectedMovie) {

      const movieDto = {
        title: this.movieTitle,
        genre: this.movieGenre,
        language: this.movieLanguage,
        duration: this.movieDuration,
        description: this.movieDescription,
        rating: this.movieRating,
        releaseDate: this.movieReleaseDate
      };

      const formData = new FormData();
      formData.append('movie', JSON.stringify(movieDto));
      if (this.selectedFile) {
        formData.append('file', this.selectedFile);
      }

      this.apiService.updateMovie(this.selectedMovie.id, formData).subscribe({
        next: () => {
          this.successMessage = 'Movie updated successfully!';
          this.resetMovieForm();
          this.loadMovies();
          this.loadAnalytics();
        },
        error: (err) => {
          if (err.status === 403 || err.status === 401) {
            this.errorMessage = 'Authentication error. Please click "Logout" at the top and log back in as Admin.';
          } else {
            this.errorMessage = err.error?.error || 'Failed to update movie.';
          }
        }
      });
    } else {

      const formData = new FormData();
      formData.append('title', this.movieTitle);
      formData.append('genre', this.movieGenre);
      formData.append('language', this.movieLanguage);
      formData.append('duration', String(this.movieDuration));
      formData.append('description', this.movieDescription);
      formData.append('rating', String(this.movieRating));
      formData.append('releaseDate', this.movieReleaseDate || new Date().toISOString().split('T')[0]);
      if (this.selectedFile) {
        formData.append('posterFile', this.selectedFile);
      }

      this.apiService.uploadMovie(formData).subscribe({
        next: () => {
          this.successMessage = 'Movie uploaded successfully!';
          this.resetMovieForm();
          this.loadMovies();
          this.loadAnalytics();
        },
        error: (err) => {
          if (err.status === 403 || err.status === 401) {
            this.errorMessage = 'Authentication error. Please click "Logout" at the top and log back in as Admin.';
          } else {
            this.errorMessage = err.error?.error || 'Failed to upload movie.';
          }
        }
      });
    }
  }

  selectMovieForEdit(movie: any): void {
    this.selectedMovie = movie;
    this.movieTitle = movie.title;
    this.movieGenre = movie.genre;
    this.movieLanguage = movie.language;
    this.movieDuration = movie.duration;
    this.movieDescription = movie.description;
    this.movieRating = movie.rating;
    this.movieReleaseDate = movie.releaseDate;
    this.selectedFile = null;
    this.previewUrl = movie.posterUrl;
  }

  deleteMovie(id: number): void {
    if (!confirm('Are you sure you want to delete this movie? All scheduled shows will be removed.')) return;
    this.errorMessage = '';
    this.successMessage = '';

    this.apiService.deleteMovie(id).subscribe({
      next: () => {
        this.successMessage = 'Movie deleted successfully!';
        this.loadMovies();
      },
      error: (err) => this.errorMessage = err.error?.error || 'Failed to delete movie.'
    });
  }

  resetMovieForm(): void {
    this.selectedMovie = null;
    this.movieTitle = '';
    this.movieGenre = '';
    this.movieLanguage = '';
    this.movieDuration = 120;
    this.movieDescription = '';
    this.movieRating = 8.0;
    this.movieReleaseDate = '';
    this.selectedFile = null;
    this.previewUrl = null;
  }

  loadTheaters(): void {
    this.apiService.getTheaters().subscribe({
      next: (res) => this.theaters = res,
      error: (err) => console.error('Error loading theaters', err)
    });
  }

  onTheaterSelect(): void {
    if (!this.selectedTheaterId) {
      this.screens = [];
      return;
    }
    this.apiService.getScreensByTheater(this.selectedTheaterId).subscribe({
      next: (res) => this.screens = res,
      error: (err) => console.error('Error loading screens', err)
    });
  }

  createTheater(): void {
    if (!this.newTheaterName || !this.newTheaterLocation) return;
    this.errorMessage = '';
    this.successMessage = '';

    const payload = { name: this.newTheaterName, location: this.newTheaterLocation };
    this.apiService.addTheater(payload).subscribe({
      next: () => {
        this.successMessage = 'Theater created successfully!';
        this.newTheaterName = '';
        this.newTheaterLocation = '';
        this.loadTheaters();
      },
      error: (err) => {
        if (err.status === 403 || err.status === 401) {
          this.errorMessage = 'Authentication error. Please click "Logout" at the top and log back in as Admin.';
        } else {
          this.errorMessage = err.error?.error || 'Failed to save theater.';
        }
      }
    });
  }

  createScreen(): void {
    if (!this.selectedTheaterId || !this.newScreenName) return;
    this.errorMessage = '';
    this.successMessage = '';

    const payload = { name: this.newScreenName, totalSeats: this.newScreenSeats };
    this.apiService.addScreen(this.selectedTheaterId, payload).subscribe({
      next: () => {
        this.successMessage = 'Screen added successfully!';
        this.newScreenName = '';
        this.onTheaterSelect();
      },
      error: (err) => {
        if (err.status === 403 || err.status === 401) {
          this.errorMessage = 'Authentication error. Please click "Logout" at the top and log back in as Admin.';
        } else {
          this.errorMessage = err.error?.error || 'Failed to save screen.';
        }
      }
    });
  }

  createShow(): void {
    if (!this.selectedMovieId || !this.selectedScreenId || !this.newShowTime) return;
    this.errorMessage = '';
    this.successMessage = '';

    const payload = {
      movieId: this.selectedMovieId,
      screenId: this.selectedScreenId,
      showTime: this.newShowTime,
      price: this.newShowPrice
    };

    this.apiService.addShow(payload).subscribe({
      next: () => {
        this.successMessage = 'Show scheduled successfully! Seats initialized.';
        this.selectedMovieId = null;
        this.selectedScreenId = null;
        this.newShowTime = '';
        this.loadShows();
        this.loadAnalytics();
      },
      error: (err) => {
        if (err.status === 403 || err.status === 401) {
          this.errorMessage = 'Authentication error. Please click "Logout" at the top and log back in as Admin.';
        } else {
          this.errorMessage = err.error?.error || 'Failed to save show.';
        }
      }
    });
  }

  loadShows(): void {
    this.apiService.getShows().subscribe({
      next: (res) => this.scheduledShows = res,
      error: (err) => console.error('Error loading shows', err)
    });
  }

  deleteShow(id: number): void {
    if (!confirm('Are you sure you want to cancel and delete this scheduled show? All tickets booked for this show will be removed.')) return;
    this.errorMessage = '';
    this.successMessage = '';

    this.apiService.deleteShow(id).subscribe({
      next: () => {
        this.successMessage = 'Show deleted successfully!';
        this.loadShows();
        this.loadAnalytics();
      },
      error: (err) => this.errorMessage = err.error?.error || 'Failed to delete show.'
    });
  }

  loadUsers(): void {
    this.apiService.getUsers().subscribe({
      next: (res) => this.users = res,
      error: (err) => console.error('Error fetching users', err)
    });
  }

  toggleBan(user: any): void {
    const nextStatus = user.status === 'BANNED' ? 'ACTIVE' : 'BANNED';
    if (!confirm(`Are you sure you want to change status of ${user.name} to ${nextStatus}?`)) return;
    this.errorMessage = '';
    this.successMessage = '';

    this.apiService.toggleUserStatus(user.id, nextStatus).subscribe({
      next: () => {
        this.successMessage = `User status updated to ${nextStatus}.`;
        this.loadUsers();
      },
      error: (err) => this.errorMessage = err.error?.error || 'Failed to update user status.'
    });
  }

  deleteUser(user: any): void {
    if (!confirm(`Are you sure you want to permanently delete user ${user.name}? This action cannot be undone.`)) return;
    this.errorMessage = '';
    this.successMessage = '';

    this.apiService.deleteUser(user.id).subscribe({
      next: () => {
        this.successMessage = `User ${user.name} deleted successfully.`;
        this.loadUsers();
      },
      error: (err) => this.errorMessage = err.error?.error || 'Failed to delete user.'
    });
  }

  loadFraudLogs(): void {
    this.apiService.getFraudLogs().subscribe({
      next: (res) => this.fraudLogs = res,
      error: (err) => console.error('Error loading fraud logs', err)
    });
  }

  verifyTicket(): void {
    if (!this.qrPayloadInput.trim()) return;
    this.verificationResult = null;
    this.errorMessage = '';

    this.apiService.verifyTicket(this.qrPayloadInput).subscribe({
      next: (res) => {
        this.verificationResult = res;
      },
      error: (err) => {
        this.errorMessage = 'QR Verification lookup failed.';
      }
    });
  }

  exportReport(): void {
    this.apiService.exportReportBlob().subscribe({
      next: (blob) => {
        const fileURL = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = fileURL;
        a.download = `bookings-report-export.csv`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(fileURL);
      },
      error: (err) => console.error('Error exporting CSV report', err)
    });
  }
}
