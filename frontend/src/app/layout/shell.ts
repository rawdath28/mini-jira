import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { Logo } from './logo';

/** Mise en page des pages connectées : barre du haut + contenu de la page. */
@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, Logo],
  template: `
    <header class="topbar">
      <a routerLink="/projects" aria-label="Accueil"><app-logo [light]="true" /></a>
      @if (auth.currentUser(); as user) {
        <div class="session">
          <span class="avatar avatar-lg">{{ initials() }}</span>
          <span class="session-name">
            {{ user.firstName }} {{ user.lastName }}
            <small>{{ user.role }}</small>
          </span>
          <button type="button" class="btn btn-ghost-light" (click)="auth.logout()">Déconnexion</button>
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
  protected readonly initials = computed(() => {
    const user = this.auth.currentUser();
    return user ? (user.firstName[0] + user.lastName[0]).toUpperCase() : '';
  });
}
