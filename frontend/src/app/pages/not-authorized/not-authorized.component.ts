import { Component } from '@angular/core';

@Component({
  selector: 'app-not-authorized',
  template: `
    <div class="d-flex flex-column align-items-center justify-content-center min-vh-100 text-center">
      <i class="bi bi-shield-x text-danger" style="font-size:5rem;"></i>
      <h2 class="mt-3 fw-bold text-danger">Accès Non Autorisé</h2>
      <p class="text-muted">Vous n'avez pas les permissions nécessaires pour accéder à cette page.</p>
      <a routerLink="/dashboard" class="btn btn-primary mt-3">
        <i class="bi bi-house me-2"></i>Retour au Dashboard
      </a>
    </div>
  `
})
export class NotAuthorizedComponent {}
