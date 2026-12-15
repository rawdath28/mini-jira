import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { AuthResponse, User } from './models';

const TOKEN_KEY = 'minijira.token';
const USER_KEY = 'minijira.user';

/**
 * Gère la session : connexion, inscription, déconnexion, et l'utilisateur courant.
 *
 * Le token JWT est gardé dans le localStorage pour survivre à un rechargement
 * de page. (Alternative plus sûre contre les failles XSS : un cookie HttpOnly,
 * mais c'est plus complexe à mettre en place côté backend.)
 *
 * L'état est exposé sous forme de SIGNAL : tous les composants qui lisent
 * currentUser() se mettent à jour automatiquement quand il change.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly user = signal<User | null>(this.restoreUser());

  /** Lecture seule pour l'extérieur : seul ce service peut modifier la session. */
  readonly currentUser = this.user.asReadonly();
  readonly isLoggedIn = computed(() => this.user() !== null);
  readonly canCreateProject = computed(() => {
    const role = this.user()?.role;
    return role === 'ADMIN' || role === 'MANAGER';
  });

  login(email: string, password: string): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>('/api/auth/login', { email, password })
      .pipe(tap((response) => this.saveSession(response)));
  }

  register(data: { email: string; password: string; firstName: string; lastName: string }): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>('/api/auth/register', data)
      .pipe(tap((response) => this.saveSession(response)));
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    this.user.set(null);
    this.router.navigate(['/login']);
  }

  /** Le token, s'il existe et n'est pas expiré. */
  token(): string | null {
    const token = localStorage.getItem(TOKEN_KEY);
    return token && !isExpired(token) ? token : null;
  }

  private saveSession(response: AuthResponse): void {
    localStorage.setItem(TOKEN_KEY, response.token);
    localStorage.setItem(USER_KEY, JSON.stringify(response.user));
    this.user.set(response.user);
  }

  /** Au chargement de la page : on reprend la session si le token est encore valide. */
  private restoreUser(): User | null {
    const token = localStorage.getItem(TOKEN_KEY);
    const user = localStorage.getItem(USER_KEY);
    if (!token || !user || isExpired(token)) {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
      return null;
    }
    return JSON.parse(user) as User;
  }
}

/**
 * Un JWT = "header.payload.signature". Le payload est du JSON en Base64 :
 * on peut le lire côté front (mais pas le modifier, la signature le protège).
 * "exp" = date d'expiration en secondes.
 */
function isExpired(token: string): boolean {
  try {
    const payload = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')));
    return typeof payload.exp !== 'number' || payload.exp * 1000 < Date.now();
  } catch {
    return true;
  }
}
