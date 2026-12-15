import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { errorMessage } from '../../core/error-message';
import { Project } from '../../core/models';
import { ProjectService } from '../../core/project.service';

/** Liste de mes projets + formulaire de création (ADMIN et MANAGER). */
@Component({
  selector: 'app-projects',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './projects.html',
})
export class Projects implements OnInit {
  private readonly projectService = inject(ProjectService);
  private readonly fb = inject(FormBuilder);
  protected readonly auth = inject(AuthService);

  protected readonly projects = signal<Project[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly showForm = signal(false);
  protected readonly saving = signal(false);
  protected readonly formError = signal<string | null>(null);

  protected readonly form = this.fb.nonNullable.group({
    // Même règle que le backend : 2 à 10 caractères, majuscules et chiffres.
    key: ['', [Validators.required, Validators.pattern(/^[A-Z][A-Z0-9]{1,9}$/)]],
    name: ['', [Validators.required, Validators.maxLength(100)]],
    description: ['', Validators.maxLength(2000)],
  });

  ngOnInit(): void {
    this.load();
  }

  protected load(): void {
    this.loading.set(true);
    this.projectService.findAll().subscribe({
      next: (projects) => {
        this.projects.set(projects);
        this.loading.set(false);
      },
      error: (err: unknown) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }

  /** Met la clé en majuscules pendant la saisie : "mj" devient "MJ". */
  protected upperKey(): void {
    const control = this.form.controls.key;
    control.setValue(control.value.toUpperCase(), { emitEvent: false });
  }

  protected create(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.formError.set(null);
    const { key, name, description } = this.form.getRawValue();
    this.projectService.create({ key, name, description: description || undefined }).subscribe({
      next: (project) => {
        // On ajoute le nouveau projet en tête de liste, sans tout recharger.
        this.projects.update((list) => [project, ...list]);
        this.form.reset();
        this.showForm.set(false);
        this.saving.set(false);
      },
      error: (err: unknown) => {
        this.formError.set(errorMessage(err));
        this.saving.set(false);
      },
    });
  }
}
