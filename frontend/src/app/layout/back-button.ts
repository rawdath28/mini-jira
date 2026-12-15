import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

/** Lien de retour : une flèche (icône SVG) suivie d'un libellé, ex. "Mes projets". */
@Component({
  selector: 'app-back-button',
  imports: [RouterLink],
  template: `
    <a class="back" [routerLink]="link()">
      <svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true">
        <path d="M19 12H5M12 19l-7-7 7-7" fill="none" stroke="currentColor" stroke-width="2"
              stroke-linecap="round" stroke-linejoin="round" />
      </svg>
      {{ label() }}
    </a>
  `,
})
export class BackButton {
  readonly link = input.required<string | unknown[]>();
  readonly label = input('Retour');
}
