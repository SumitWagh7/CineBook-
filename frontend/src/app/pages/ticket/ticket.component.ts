import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-ticket',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './ticket.component.html',
  styleUrls: ['./ticket.component.css']
})
export class TicketComponent implements OnInit {
  bookingId!: number;
  booking: any = null;
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private apiService: ApiService
  ) {}

  ngOnInit(): void {
    this.bookingId = Number(this.route.snapshot.paramMap.get('bookingId'));
    this.fetchBookingDetails();
  }

  fetchBookingDetails(): void {
    this.apiService.getBooking(this.bookingId).subscribe({
      next: (res) => this.booking = res,
      error: (err) => {
        this.errorMessage = 'Failed to load booking details.';
        console.error(err);
      }
    });
  }

  downloadPDF(): void {
    if (!this.bookingId) return;

    this.apiService.downloadTicketBlob(this.bookingId).subscribe({
      next: (blob) => {
        const fileURL = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = fileURL;
        a.download = `ticket-MOV-${this.bookingId}.pdf`;
        document.body.appendChild(a);
        a.click();
        document.body.removeChild(a);
        URL.revokeObjectURL(fileURL);
      },
      error: (err) => console.error('Error downloading ticket PDF', err)
    });
  }
}
