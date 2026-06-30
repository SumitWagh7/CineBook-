import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email = '';
  password = '';
  errorMessage = '';

  showForgot = false;
  forgotEmail = '';
  newPassword = '';
  successMessage = '';

  constructor(private apiService: ApiService, private router: Router) {}

  login(): void {
    this.errorMessage = '';
    this.successMessage = '';

    this.apiService.login({ email: this.email, password: this.password }).subscribe({
      next: (res) => {
        localStorage.setItem('jwt_token', res.token);
        localStorage.setItem('user_role', res.role);
        localStorage.setItem('user_name', res.name);
        localStorage.setItem('user_email', res.email);

        if (res.role === 'ADMIN') {
          this.router.navigate(['/admin']);
        } else {
          this.router.navigate(['/']);
        }
      },
      error: (err) => {
        const msg = err.error?.message || err.error?.error || '';
        if (msg.toLowerCase().includes('not verified') || msg.toLowerCase().includes('verification')) {
          this.errorMessage = 'Account not verified. Redirecting to verification page...';
          setTimeout(() => {
            this.router.navigate(['/verify-account'], { queryParams: { email: this.email } });
          }, 1500);
        } else {
          this.errorMessage = msg || 'Invalid credentials. Please try again.';
        }
      }
    });
  }

  forgotPassword(): void {
    this.errorMessage = '';
    this.successMessage = '';

    this.apiService.forgotPassword({ email: this.forgotEmail, newPassword: this.newPassword }).subscribe({
      next: () => {
        this.successMessage = 'Password updated successfully! You can now log in.';
        this.showForgot = false;
        this.email = this.forgotEmail;
        this.password = '';
      },
      error: (err) => {
        this.errorMessage = err.error?.error || 'Failed to reset password. Verify email.';
      }
    });
  }
}
