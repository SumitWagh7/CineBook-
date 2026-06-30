import { Injectable } from '@angular/core';
import { Observable, Subject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class WebsocketService {
  private stompClient: any = null;
  private seatUpdatesSubject = new Subject<any[]>();

  constructor() {}

  connect(showId: number): Observable<any[]> {
    Promise.all([
      import('sockjs-client'),
      import('@stomp/stompjs')
    ]).then(([SockJSModule, StompModule]) => {
      const SockJSClass = SockJSModule.default || SockJSModule;

      const socket = new SockJSClass('http://localhost:8080/ws');

      const StompObj = StompModule.Stomp || (StompModule as any).default?.Stomp;
      this.stompClient = StompObj.over(socket);

      this.stompClient.debug = () => {};

      this.stompClient.connect({}, () => {
        this.stompClient.subscribe(`/topic/seats/${showId}`, (message: any) => {
          if (message.body) {
            this.seatUpdatesSubject.next(JSON.parse(message.body));
          }
        });
      }, (error: any) => {
        console.error('WebSocket connection error, reconnecting in 5s...', error);
        setTimeout(() => this.connect(showId), 5000);
      });
    }).catch(err => {
      console.error('Failed to dynamically import WebSocket packages:', err);
    });

    return this.seatUpdatesSubject.asObservable();
  }

  disconnect(): void {
    if (this.stompClient) {
      try {
        this.stompClient.disconnect();
      } catch (e) {

      }
      this.stompClient = null;
    }
  }
}
