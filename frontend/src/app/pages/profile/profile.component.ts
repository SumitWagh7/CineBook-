import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {
  userName = '';
  userEmail = '';
  userRole = '';
  bookings: any[] = [];

  successMessage = '';
  errorMessage = '';

  constructor(private apiService: ApiService) {}

  ngOnInit(): void {
    this.userName = localStorage.getItem('user_name') || '';
    this.userEmail = localStorage.getItem('user_email') || '';
    this.userRole = localStorage.getItem('user_role') || '';

    this.fetchBookingHistory();
  }

  fetchBookingHistory(): void {
    this.apiService.getBookingHistory().subscribe({
      next: (res) => this.bookings = res,
      error: (err) => console.error('Error fetching bookings', err)
    });
  }

  cancelBooking(bookingId: number): void {
    if (!confirm('Are you sure you want to cancel this booking? This will revert the seat locks and refund payments.')) {
      return;
    }

    this.errorMessage = '';
    this.successMessage = '';

    this.apiService.cancelBooking(bookingId).subscribe({
      next: (res) => {
        this.successMessage = res.message;
        this.fetchBookingHistory();
      },
      error: (err) => {
        this.errorMessage = err.error?.error || 'Failed to cancel reservation.';
      }
    });
  }

  isCancellationAllowed(showTimeStr: string): boolean {
    const showTime = new Date(showTimeStr);
    const limitTime = new Date(showTime.getTime() - (2 * 60 * 60 * 1000));
    return new Date() < limitTime;
  }
}
