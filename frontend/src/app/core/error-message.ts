import { HttpErrorResponse } from '@angular/common/http';
import { ApiError } from './models';

/** Transforme une erreur HTTP en message lisible pour l'utilisateur. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return 'Impossible de joindre le serveur. Le backend est-il lancé ?';
    }
    const body = error.error as Partial<ApiError> | null;
    if (body?.errors) {
      // Erreurs de validation : "email : must be a well-formed email address"
      return Object.entries(body.errors)
        .map(([field, message]) => `${field} : ${message}`)
        .join(' · ');
    }
    if (body?.detail) {
      return body.detail;
    }
  }
  return 'Une erreur inattendue est survenue.';
}
