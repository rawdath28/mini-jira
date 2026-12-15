import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

/** Composant racine : il affiche simplement la page correspondant à l'URL. */
@Component({
  selector: 'app-root',
  imports: [RouterOutlet],
  template: '<router-outlet />',
})
export class App {}
