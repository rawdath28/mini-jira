import { Component, input } from '@angular/core';

/** Le logo Mini Jira (même dessin que le favicon), réutilisable partout. */
@Component({
  selector: 'app-logo',
  template: `
    <span class="logo" [class.logo-light]="light()">
      <img src="favicon.svg" alt="" [width]="size()" [height]="size()" />
      <span class="logo-text">Mini<strong>Jira</strong></span>
    </span>
  `,
})
export class Logo {
  /** Taille de l'icône en pixels. */
  readonly size = input(28);
  /** Texte blanc, pour un fond foncé. */
  readonly light = input(false);
}
