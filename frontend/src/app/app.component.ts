import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterLink, Router } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  title = 'AI Movie Booking System';
  isLoggedIn = false;
  isAdmin = false;
  userName = '';

  constructor(private router: Router) {}

  ngOnInit(): void {
    this.checkLoginStatus();
    this.router.events.subscribe(() => {
      this.checkLoginStatus();
    });
  }

  checkLoginStatus(): void {
    const token = localStorage.getItem('jwt_token');
    const role = localStorage.getItem('user_role');
    const name = localStorage.getItem('user_name');

    this.isLoggedIn = !!token;
    this.isAdmin = token && role === 'ADMIN' ? true : false;
    this.userName = name || '';
  }

  logout(): void {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user_role');
    localStorage.removeItem('user_name');
    localStorage.removeItem('user_email');
    this.isLoggedIn = false;
    this.isAdmin = false;
    this.userName = '';

    this.router.navigate(['/login']);
  }
}
