import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  name = '';
  email = '';
  password = '';
  errorMessage = '';
  successMessage = '';

  constructor(private apiService: ApiService, private router: Router) {}

  register(): void {
    this.errorMessage = '';
    this.successMessage = '';

    const payload = { name: this.name, email: this.email, password: this.password };
    this.apiService.register(payload).subscribe({
      next: (res: any) => {
        this.successMessage = 'Registration successful! Account verification required. Redirecting...';
        setTimeout(() => {
          this.router.navigate(['/verify-account'], { queryParams: { email: this.email } });
        }, 1500);
      },
      error: (err) => {
        this.errorMessage = err.error?.error || 'Registration failed. Check details.';
      }
    });
  }
}
