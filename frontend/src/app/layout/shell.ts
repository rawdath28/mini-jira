import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';

/** Mise en page des pages connectées : barre du haut + contenu de la page. */
@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink],
  template: `
    <header class="topbar">
      <a routerLink="/projects" class="brand">Mini Jira</a>
      @if (auth.currentUser(); as user) {
        <div class="session">
          <span>{{ user.firstName }} {{ user.lastName }}</span>
          <span class="badge">{{ user.role }}</span>
          <button type="button" class="btn btn-ghost" (click)="auth.logout()">Déconnexion</button>
        </div>
      }
    </header>
    <main class="container">
      <router-outlet />
    </main>
  `,
})
export class Shell {
  protected readonly auth = inject(AuthService);
}
