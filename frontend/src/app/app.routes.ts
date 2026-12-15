import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/auth.guard';
import { Shell } from './layout/shell';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [guestGuard],
    // loadComponent : la page n'est téléchargée que quand on y va ("lazy loading").
    loadComponent: () => import('./pages/login/login').then((m) => m.Login),
  },
  {
    // Toutes les pages connectées partagent la même mise en page (Shell).
    path: '',
    component: Shell,
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'projects' },
      {
        path: 'projects',
        loadComponent: () => import('./pages/projects/projects').then((m) => m.Projects),
      },
      {
        path: 'projects/:key',
        loadComponent: () => import('./pages/board/board').then((m) => m.Board),
      },
      {
        path: 'tickets/:ticketKey',
        loadComponent: () => import('./pages/ticket-detail/ticket-detail').then((m) => m.TicketDetail),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
