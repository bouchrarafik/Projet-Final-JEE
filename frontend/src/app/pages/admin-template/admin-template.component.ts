import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-admin-template',
  templateUrl: './admin-template.component.html',
  styleUrls: ['./admin-template.component.css']
})
export class AdminTemplateComponent implements OnInit {
  users: any[] = [];
  roles: any[] = [];
  loading = false;
  errorMessage = '';

  constructor(public authService: AuthService, private http: HttpClient) {}

  ngOnInit(): void {
    this.loadUsers();
    this.loadRoles();
  }

  loadUsers(): void {
    this.loading = true;
    this.http.get<any[]>(`${environment.backendHost}/api/admin/users`).subscribe({
      next: (data) => { this.users = data; this.loading = false; },
      error: (err) => { this.errorMessage = err.message; this.loading = false; }
    });
  }

  loadRoles(): void {
    this.http.get<any[]>(`${environment.backendHost}/api/admin/roles`).subscribe({
      next: (data) => this.roles = data,
      error: () => {}
    });
  }

  deleteUser(id: number): void {
    if (!confirm('Supprimer cet utilisateur?')) return;
    this.http.delete(`${environment.backendHost}/api/admin/users/${id}`).subscribe({
      next: () => this.users = this.users.filter(u => u.id !== id),
      error: (err) => this.errorMessage = err.message
    });
  }
}
