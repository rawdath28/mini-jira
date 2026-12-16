import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { errorMessage } from '../../core/error-message';
import { Logo } from '../../layout/logo';

/** Page de connexion ET d'inscription (deux onglets). */
@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, Logo],
  templateUrl: './login.html',
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  protected readonly mode = signal<'login' | 'register'>('login');
  /** Les identifiants de démo ne s'affichent qu'en local, jamais sur le site en ligne. */
  protected readonly isLocal = location.hostname === 'localhost';
  protected readonly loading = signal(false);
  protected readonly error = signal<string | null>(null);

  // Formulaires "réactifs" : les règles de validation sont dans le code,
  // et reprennent celles du backend (mêmes longueurs, même format).
  protected readonly loginForm = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  protected readonly registerForm = this.fb.nonNullable.group({
    firstName: ['', [Validators.required, Validators.maxLength(100)]],
    lastName: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  protected switchMode(mode: 'login' | 'register'): void {
    this.mode.set(mode);
    this.error.set(null);
  }

  protected submit(): void {
    const form = this.mode() === 'login' ? this.loginForm : this.registerForm;
    if (form.invalid) {
      form.markAllAsTouched(); // affiche les erreurs sous les champs
      return;
    }
    this.loading.set(true);
    this.error.set(null);

    const request =
      this.mode() === 'login'
        ? this.auth.login(this.loginForm.getRawValue().email, this.loginForm.getRawValue().password)
        : this.auth.register(this.registerForm.getRawValue());

    request.subscribe({
      next: () => this.router.navigate(['/projects']),
      error: (err: unknown) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }
}
