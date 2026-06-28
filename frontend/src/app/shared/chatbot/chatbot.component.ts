import { Component } from '@angular/core';
import { ChatbotService, ChatMessage } from '../../services/chatbot.service';

interface Message {
  text: string;
  sender: 'user' | 'bot';
  time: Date;
}

@Component({
  selector: 'app-chatbot',
  templateUrl: './chatbot.component.html',
  styleUrls: ['./chatbot.component.css']
})
export class ChatbotComponent {
  messages: Message[] = [
    { text: "Bonjour! Je suis votre assistant bancaire intelligent. Comment puis-je vous aider aujourd'hui?", sender: 'bot', time: new Date() }
  ];
  userInput = '';
  isTyping = false;

  constructor(private chatbotService: ChatbotService) {}

  sendMessage(): void {
    if (!this.userInput.trim()) return;
    const userMsg = this.userInput.trim();
    this.messages.push({ text: userMsg, sender: 'user', time: new Date() });
    this.userInput = '';
    this.isTyping = true;
    this.chatbotService.sendMessage(userMsg).subscribe({
      next: (response) => {
        this.isTyping = false;
        this.messages.push({ text: response.message, sender: 'bot', time: new Date() });
        setTimeout(() => this.scrollToBottom(), 100);
      },
      error: () => {
        this.isTyping = false;
        this.messages.push({ text: 'Désolé, une erreur est survenue. Veuillez réessayer.', sender: 'bot', time: new Date() });
      }
    });
    setTimeout(() => this.scrollToBottom(), 100);
  }

  onKeyPress(event: KeyboardEvent): void {
    if (event.key === 'Enter') this.sendMessage();
  }

  scrollToBottom(): void {
    const chatBox = document.getElementById('chat-box');
    if (chatBox) chatBox.scrollTop = chatBox.scrollHeight;
  }

  clearChat(): void {
    this.messages = [{ text: "Bonjour! Comment puis-je vous aider?", sender: 'bot', time: new Date() }];
  }
}
