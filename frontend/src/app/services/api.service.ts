import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ApiService {
  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  register(payload: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/auth/register`, payload);
  }

  verifyAccount(email: string, otp: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/auth/verify`, { email, otp });
  }

  resendOtp(email: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/auth/resend-otp`, { email });
  }

  login(payload: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/auth/login`, payload);
  }

  forgotPassword(payload: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/auth/forgot-password`, payload);
  }

  getMovies(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/movies`);
  }

  searchMovies(title?: string, genre?: string, language?: string, rating?: number): Observable<any[]> {
    let params: any = {};
    if (title) params.title = title;
    if (genre) params.genre = genre;
    if (language) params.language = language;
    if (rating) params.rating = rating;
    return this.http.get<any[]>(`${this.baseUrl}/movies/search`, { params });
  }

  getMovie(id: number): Observable<any> {
    return this.http.get(`${this.baseUrl}/movies/${id}`);
  }

  getShow(id: number): Observable<any> {
    return this.http.get(`${this.baseUrl}/shows/${id}`);
  }

  getShowsByMovie(movieId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/shows/movie/${movieId}`);
  }

  getSeatsForShow(showId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/shows/${showId}/seats`);
  }

  reserveSeats(showId: number, seatNumbers: string[]): Observable<any> {
    return this.http.post(`${this.baseUrl}/shows/${showId}/reserve`, { seatNumbers });
  }

  releaseSeats(showId: number, seatNumbers: string[]): Observable<any> {
    return this.http.post(`${this.baseUrl}/shows/${showId}/release`, { seatNumbers });
  }

  getTheaters(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/shows/theaters`);
  }

  getScreensByTheater(theaterId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/shows/theaters/${theaterId}/screens`);
  }

  bookTickets(payload: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/bookings`, payload);
  }

  getBookingHistory(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/bookings/history`);
  }

  getBooking(id: number): Observable<any> {
    return this.http.get(`${this.baseUrl}/bookings/${id}`);
  }

  cancelBooking(id: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/bookings/${id}/cancel`, {});
  }

  downloadTicketBlob(id: number): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/bookings/${id}/download`, { responseType: 'blob' });
  }

  getReviewsByMovie(movieId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/reviews/movie/${movieId}`);
  }

  addReview(payload: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/reviews`, payload);
  }

  getRecommendations(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/ai/recommendations`);
  }

  sendMessageToChatbot(message: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/ai/chatbot`, { message });
  }

  addMovie(formData: FormData): Observable<any> {
    return this.http.post(`${this.baseUrl}/admin/movies`, formData);
  }

  uploadMovie(formData: FormData): Observable<any> {
    return this.http.post(`${this.baseUrl}/admin/movies/upload`, formData);
  }

  updateMovie(id: number, formData: FormData): Observable<any> {
    return this.http.put(`${this.baseUrl}/admin/movies/${id}`, formData);
  }

  deleteMovie(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/admin/movies/${id}`);
  }

  addTheater(payload: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/admin/theaters`, payload);
  }

  addScreen(theaterId: number, payload: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/admin/theaters/${theaterId}/screens`, payload);
  }

  addShow(payload: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/admin/shows`, payload);
  }

  getShows(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/shows`);
  }

  deleteShow(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/admin/shows/${id}`);
  }

  getUsers(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/admin/users`);
  }

  toggleUserStatus(userId: number, status: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/admin/users/${userId}/status`, { status });
  }

  deleteUser(userId: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/admin/users/${userId}`);
  }

  getFraudLogs(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/admin/fraud/logs`);
  }

  verifyTicket(qrPayload: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/admin/tickets/verify`, { qrPayload });
  }

  getAnalyticsDashboard(): Observable<any> {
    return this.http.get(`${this.baseUrl}/admin/analytics/dashboard`);
  }

  exportReportBlob(): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/admin/reports/export`, { responseType: 'blob' });
  }
}
