import { DatePipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { errorMessage } from '../../core/error-message';
import { catchError, forkJoin, map, of, switchMap } from 'rxjs';
import { Project, Ticket } from '../../core/models';
import { TicketService } from '../../core/ticket.service';
import { ProjectService } from '../../core/project.service';

/** Résumé des tickets d'un projet, pour la barre de progression des cartes. */
interface ProjectStats {
  total: number;
  inProgress: number;
  done: number;
}

/** Liste de mes projets + formulaire de création (ADMIN et MANAGER). */
@Component({
  selector: 'app-projects',
  imports: [ReactiveFormsModule, RouterLink, DatePipe],
  templateUrl: './projects.html',
})
export class Projects implements OnInit {
  private readonly projectService = inject(ProjectService);
  private readonly ticketService = inject(TicketService);
  private readonly fb = inject(FormBuilder);
  protected readonly auth = inject(AuthService);

  protected readonly projects = signal<Project[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly showForm = signal(false);
  protected readonly saving = signal(false);
  protected readonly formError = signal<string | null>(null);

  /** Statistiques par clé de projet ("MJ" -> { total, inProgress, done }). */
  protected readonly stats = signal<Record<string, ProjectStats>>({});
  protected readonly search = signal('');

  protected readonly filtered = computed(() => {
    const term = this.search().trim().toLowerCase();
    return this.projects().filter(
      (p) => !term || p.name.toLowerCase().includes(term) || p.key.toLowerCase().includes(term),
    );
  });

  /** Chiffres du bandeau du haut, calculés à partir des stats de chaque projet. */
  protected readonly totals = computed(() => {
    const all = Object.values(this.stats());
    return {
      tickets: all.reduce((sum, s) => sum + s.total, 0),
      inProgress: all.reduce((sum, s) => sum + s.inProgress, 0),
      done: all.reduce((sum, s) => sum + s.done, 0),
    };
  });

  protected readonly firstName = computed(() => this.auth.currentUser()?.firstName ?? '');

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
    this.projectService
      .findAll()
      .pipe(
        // Pour chaque projet, on charge ses tickets en parallèle afin d'afficher
        // la progression. (Avec beaucoup de projets, on ferait plutôt un endpoint
        // de statistiques côté backend, pour n'avoir qu'une seule requête.)
        switchMap((projects) => {
          this.projects.set(projects);
          this.loading.set(false);
          if (projects.length === 0) {
            return of([]);
          }
          return forkJoin(
            projects.map((p) =>
              this.ticketService.findByProject(p.key).pipe(
                map((tickets) => [p.key, toStats(tickets)] as const),
                catchError(() => of([p.key, toStats([])] as const)),
              ),
            ),
          );
        }),
      )
      .subscribe({
        next: (entries) => this.stats.set(Object.fromEntries(entries)),
      error: (err: unknown) => {
        this.error.set(errorMessage(err));
        this.loading.set(false);
      },
    });
  }

  /** Pourcentage de tickets terminés (0 si aucun ticket). */
  protected progress(key: string): number {
    const s = this.stats()[key];
    return s && s.total > 0 ? Math.round((s.done / s.total) * 100) : 0;
  }

  /** Une couleur stable par projet, calculée à partir de sa clé. */
  protected hue(key: string): number {
    let hash = 0;
    for (const char of key) {
      hash = (hash * 31 + char.charCodeAt(0)) % 360;
    }
    return hash;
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
        this.stats.update((all) => ({ ...all, [project.key]: toStats([]) }));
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

function toStats(tickets: Ticket[]): ProjectStats {
  return {
    total: tickets.length,
    inProgress: tickets.filter((t) => t.status === 'IN_PROGRESS' || t.status === 'IN_REVIEW').length,
    done: tickets.filter((t) => t.status === 'DONE').length,
  };
}
