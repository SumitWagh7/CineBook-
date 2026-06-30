import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService } from '../../services/api.service';

interface ChatMessage {
  text: string;
  sender: 'user' | 'bot';
  timestamp: Date;
}

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {
  movies: any[] = [];
  recommendedMovies: any[] = [];

  searchTitle = '';
  searchGenre = '';
  searchLanguage = '';
  searchRating: number | undefined;

  isLoggedIn = false;

  showChat = false;
  chatInput = '';
  chatMessages: ChatMessage[] = [];
  chatLoading = false;

  constructor(private apiService: ApiService) {}

  ngOnInit(): void {
    this.isLoggedIn = !!localStorage.getItem('jwt_token');
    this.fetchMovies();
    if (this.isLoggedIn) {
      this.fetchRecommendations();
    }

    this.chatMessages.push({
      text: 'Hi there! I am your AI Cinema Assistant. Ask me anything about show timings, ticket prices, movie recommendations, or booking support!',
      sender: 'bot',
      timestamp: new Date()
    });
  }

  fetchMovies(): void {
    this.apiService.getMovies().subscribe({
      next: (res) => {
        this.movies = res;
      },
      error: (err) => console.error('Error fetching movies', err)
    });
  }

  fetchRecommendations(): void {
    this.apiService.getRecommendations().subscribe({
      next: (res) => {
        this.recommendedMovies = res;
      },
      error: (err) => console.error('Error loading suggestions', err)
    });
  }

  search(): void {
    this.apiService.searchMovies(
      this.searchTitle || undefined,
      this.searchGenre || undefined,
      this.searchLanguage || undefined,
      this.searchRating || undefined
    ).subscribe({
      next: (res) => {
        this.movies = res;
      },
      error: (err) => console.error('Error searching movies', err)
    });
  }

  resetFilters(): void {
    this.searchTitle = '';
    this.searchGenre = '';
    this.searchLanguage = '';
    this.searchRating = undefined;
    this.fetchMovies();
  }

  toggleChat(): void {
    this.showChat = !this.showChat;
  }

  sendChatMessage(): void {
    if (!this.chatInput.trim()) return;

    const userText = this.chatInput;
    this.chatMessages.push({
      text: userText,
      sender: 'user',
      timestamp: new Date()
    });
    this.chatInput = '';
    this.chatLoading = true;

    this.scrollToBottom();

    if (!this.isLoggedIn) {
      setTimeout(() => {
        this.chatMessages.push({
          text: 'Please log in to chat with the AI assistant and retrieve personalized recommendations.',
          sender: 'bot',
          timestamp: new Date()
        });
        this.chatLoading = false;
        this.scrollToBottom();
      }, 800);
      return;
    }

    this.apiService.sendMessageToChatbot(userText).subscribe({
      next: (res) => {
        this.chatMessages.push({
          text: res.response,
          sender: 'bot',
          timestamp: new Date()
        });
        this.chatLoading = false;
        this.scrollToBottom();
      },
      error: (err) => {
        this.chatMessages.push({
          text: 'Sorry, I encountered an issue processing your request. Please try again.',
          sender: 'bot',
          timestamp: new Date()
        });
        this.chatLoading = false;
        this.scrollToBottom();
      }
    });
  }

  scrollToBottom(): void {
    setTimeout(() => {
      const container = document.getElementById('chat-body');
      if (container) {
        container.scrollTop = container.scrollHeight;
      }
    }, 50);
  }
}
