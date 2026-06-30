import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-payment',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './payment.component.html',
  styleUrls: ['./payment.component.css']
})
export class PaymentComponent implements OnInit {
  showId!: number;
  checkoutData: any = null;
  show: any = null;

  cardName = '';
  cardNumber = '';
  expiry = '';
  cvv = '';
  paymentMethod = 'Credit Card';

  errorMessage = '';
  isProcessing = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private apiService: ApiService
  ) {}

  ngOnInit(): void {
    this.showId = Number(this.route.snapshot.paramMap.get('bookingId'));

    const data = sessionStorage.getItem('booking_checkout');
    if (!data) {
      this.router.navigate(['/']);
      return;
    }
    this.checkoutData = JSON.parse(data);
    this.fetchShowDetails();
  }

  fetchShowDetails(): void {
    this.apiService.getShow(this.showId).subscribe({
      next: (res) => this.show = res,
      error: (err) => console.error('Error fetching show details', err)
    });
  }

  getRunningCost(): number {
    if (!this.show || !this.checkoutData) return 0;
    return this.show.price * this.checkoutData.seatNumbers.length;
  }

  submitPayment(): void {
    this.errorMessage = '';
    this.isProcessing = true;

    const payload = {
      showId: this.showId,
      seatNumbers: this.checkoutData.seatNumbers,
      paymentMethod: this.paymentMethod,
      cardNumber: this.cardNumber
    };

    this.apiService.bookTickets(payload).subscribe({
      next: (res) => {

        sessionStorage.removeItem('booking_checkout');

        this.router.navigate(['/ticket', res.id]);
      },
      error: (err) => {
        this.isProcessing = false;
        this.errorMessage = err.error?.error || 'Payment transaction failed. Please try again.';
      }
    });
  }
}
