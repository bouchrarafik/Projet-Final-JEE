import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface ChatMessage {
  message: string;
  sender: string;
  type: string;
}

@Injectable({ providedIn: 'root' })
export class ChatbotService {
  constructor(private http: HttpClient) {}

  sendMessage(message: string): Observable<ChatMessage> {
    return this.http.post<ChatMessage>(`${environment.backendHost}/api/chatbot/message`, {
      message,
      sender: 'user',
      type: 'text'
    });
  }
}
