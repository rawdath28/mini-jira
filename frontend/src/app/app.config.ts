import { provideHttpClient, withFetch, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { routes } from './app.routes';
import { authInterceptor } from './core/auth.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    // withComponentInputBinding : les paramètres d'URL (:key) arrivent dans les input() des composants.
    provideRouter(routes, withComponentInputBinding()),
    // HttpClient, avec notre interceptor qui ajoute le token à chaque requête.
    provideHttpClient(withFetch(), withInterceptors([authInterceptor])),
  ],
};
