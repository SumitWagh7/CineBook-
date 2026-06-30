import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { WebsocketService } from '../../services/websocket.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-seat-selection',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './seat-selection.component.html',
  styleUrls: ['./seat-selection.component.css']
})
export class SeatSelectionComponent implements OnInit, OnDestroy {
  showId!: number;
  show: any = null;
  seats: any[] = [];
  selectedSeats: string[] = [];
  errorMessage = '';
  currentUserEmail = localStorage.getItem('user_email') || '';

  rowLetters = ['A', 'B', 'C', 'D', 'E', 'F'];
  seatsByRow: { [key: string]: any[] } = {};

  private wsSubscription!: Subscription;

  timerInterval: any = null;
  reservationTimeLeft = 300;
  showTimer = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private apiService: ApiService,
    private websocketService: WebsocketService
  ) {}

  ngOnInit(): void {
    this.showId = Number(this.route.snapshot.paramMap.get('showId'));
    this.fetchShowDetails();
    this.fetchSeats();

    this.wsSubscription = this.websocketService.connect(this.showId).subscribe({
      next: (seatsList) => {
        this.seats = seatsList;
        this.syncUserReservations(seatsList);
        this.groupSeatsByRow(seatsList);
      },
      error: (err) => console.error('WS seat sync issue: ', err)
    });
  }

  ngOnDestroy(): void {

    this.websocketService.disconnect();
    if (this.wsSubscription) {
      this.wsSubscription.unsubscribe();
    }
    this.clearInterval();
  }

  fetchShowDetails(): void {
    this.apiService.getShow(this.showId).subscribe({
      next: (res) => this.show = res,
      error: (err) => console.error('Error fetching show', err)
    });
  }

  fetchSeats(): void {
    this.apiService.getSeatsForShow(this.showId).subscribe({
      next: (res) => {
        this.seats = res;
        this.syncUserReservations(res);
        this.groupSeatsByRow(res);
      },
      error: (err) => console.error('Error loading seats', err)
    });
  }

  syncUserReservations(seatsList: any[]): void {
    const userReservedSeats: string[] = [];
    seatsList.forEach(seat => {
      if (seat.status === 'RESERVED' && seat.reservedByUser && seat.reservedByUser.email === this.currentUserEmail) {
        userReservedSeats.push(seat.seatNumber);
      }
    });

    userReservedSeats.forEach(num => {
      if (!this.selectedSeats.includes(num)) {
        this.selectedSeats.push(num);
      }
    });

    this.selectedSeats = this.selectedSeats.filter(num => {
      const seat = seatsList.find(s => s.seatNumber === num);
      if (!seat) return false;
      if (seat.status === 'AVAILABLE') return true;
      if (seat.status === 'RESERVED' && seat.reservedByUser && seat.reservedByUser.email === this.currentUserEmail) return true;
      return false;
    });

    if (this.selectedSeats.length > 0) {
      if (!this.timerInterval) {
        let minTimeLeft = 300;
        seatsList.forEach(seat => {
          if (seat.status === 'RESERVED' && seat.reservedByUser && seat.reservedByUser.email === this.currentUserEmail && seat.reservationExpiry) {
            const expiry = new Date(seat.reservationExpiry).getTime();
            const now = new Date().getTime();
            const secondsLeft = Math.max(0, Math.floor((expiry - now) / 1000));
            if (secondsLeft < minTimeLeft) {
              minTimeLeft = secondsLeft;
            }
          }
        });
        this.reservationTimeLeft = minTimeLeft > 0 ? minTimeLeft : 300;
        this.startTimer();
      }
    } else {
      this.stopTimer();
    }
  }

  groupSeatsByRow(seatsList: any[]): void {
    this.seatsByRow = {};
    for (const letter of this.rowLetters) {
      this.seatsByRow[letter] = [];
    }

    seatsList.forEach((seat) => {
      const letter = seat.seatNumber.charAt(0);
      if (this.seatsByRow[letter]) {
        this.seatsByRow[letter].push(seat);
      }
    });

    for (const letter of this.rowLetters) {
      this.seatsByRow[letter].sort((a, b) => {
        const numA = parseInt(a.seatNumber.substring(1));
        const numB = parseInt(b.seatNumber.substring(1));
        return numA - numB;
      });
    }
  }

  toggleSeatSelection(seat: any): void {
    this.errorMessage = '';

    const isSelected = this.selectedSeats.includes(seat.seatNumber);

    if (isSelected) {

      this.apiService.releaseSeats(this.showId, [seat.seatNumber]).subscribe({
        next: () => {
          this.selectedSeats = this.selectedSeats.filter(num => num !== seat.seatNumber);
          if (this.selectedSeats.length === 0) {
            this.stopTimer();
          }
        },
        error: (err) => this.errorMessage = err.error?.error || 'Failed to release seat hold.'
      });
    } else {

      if (seat.status !== 'AVAILABLE' &&
          !(seat.status === 'RESERVED' && seat.reservedByUser && seat.reservedByUser.email === this.currentUserEmail)) {
        this.errorMessage = 'Seat ' + seat.seatNumber + ' is already reserved or booked.';
        return;
      }

      this.apiService.reserveSeats(this.showId, [seat.seatNumber]).subscribe({
        next: () => {
          this.selectedSeats.push(seat.seatNumber);
          if (this.selectedSeats.length === 1) {
            this.startTimer();
          }
        },
        error: (err) => {
          this.errorMessage = err.error?.error || 'Seat has already been reserved by another customer.';
          this.fetchSeats();
        }
      });
    }
  }

  isSeatSelected(seatNumber: string): boolean {
    return this.selectedSeats.includes(seatNumber);
  }

  getRunningCost(): number {
    if (!this.show) return 0;
    return this.show.price * this.selectedSeats.length;
  }

  getSeatClass(seat: any): string {
    if (seat.status === 'BOOKED') return 'seat-booked';
    if (this.isSeatSelected(seat.seatNumber)) return 'seat-selected';
    if (seat.status === 'RESERVED') return 'seat-reserved';
    return 'seat-available';
  }

  startTimer(): void {
    this.clearInterval();
    this.reservationTimeLeft = 300;
    this.showTimer = true;

    this.timerInterval = setInterval(() => {
      this.reservationTimeLeft--;
      if (this.reservationTimeLeft <= 0) {
        this.onTimerExpire();
      }
    }, 1000);
  }

  stopTimer(): void {
    this.clearInterval();
    this.showTimer = false;
  }

  clearInterval(): void {
    if (this.timerInterval) {
      clearInterval(this.timerInterval);
      this.timerInterval = null;
    }
  }

  onTimerExpire(): void {
    this.stopTimer();
    this.errorMessage = 'Reservation timer expired! Your seat holds have been released.';

    if (this.selectedSeats.length > 0) {
      this.apiService.releaseSeats(this.showId, this.selectedSeats).subscribe({
        next: () => {
          this.selectedSeats = [];
          this.fetchSeats();
        }
      });
    }
  }

  getFormattedTime(): string {
    const mins = Math.floor(this.reservationTimeLeft / 60);
    const secs = this.reservationTimeLeft % 60;
    return `${mins}:${secs < 10 ? '0' : ''}${secs}`;
  }

  proceedToPayment(): void {
    if (this.selectedSeats.length === 0) {
      this.errorMessage = 'Please select at least one seat to book.';
      return;
    }

    const checkoutState = {
      showId: this.showId,
      seatNumbers: this.selectedSeats
    };

    sessionStorage.setItem('booking_checkout', JSON.stringify(checkoutState));
    this.router.navigate(['/payment', this.showId]);
  }
}
