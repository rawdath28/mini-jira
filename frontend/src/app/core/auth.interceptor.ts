import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Un "interceptor" s'exécute sur CHAQUE requête HTTP de l'appli.
 * 1. Il ajoute automatiquement "Authorization: Bearer <token>".
 * 2. Si le backend répond 401 (token expiré ou invalide), il déconnecte
 *    l'utilisateur et le renvoie vers la page de connexion.
 */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const token = auth.token();

  const authRequest = token
    ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : request;

  return next(authRequest).pipe(
    catchError((error: unknown) => {
      const isLoginCall = request.url.startsWith('/api/auth/');
      if (error instanceof HttpErrorResponse && error.status === 401 && !isLoginCall) {
        auth.logout();
      }
      return throwError(() => error);
    }),
  );
};
