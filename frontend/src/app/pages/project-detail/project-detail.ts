import { Component, inject, input, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { errorMessage } from '../../core/error-message';
import { Project, User } from '../../core/models';
import { ProjectService } from '../../core/project.service';

/**
 * Page d'un projet. Le board Kanban viendra s'ajouter ici à l'étape suivante.
 * La clé du projet arrive depuis l'URL (/projects/MJ) directement dans l'input
 * "key", grâce à withComponentInputBinding() dans app.config.ts.
 */
@Component({
  selector: 'app-project-detail',
  imports: [RouterLink],
  template: `
    <a routerLink="/projects" class="back">← Mes projets</a>
    @if (error()) {
      <p class="alert">{{ error() }}</p>
    } @else if (project(); as p) {
      <div class="page-header">
        <h1><span class="project-key">{{ p.key }}</span> {{ p.name }}</h1>
      </div>
      @if (p.description) {
        <p class="muted">{{ p.description }}</p>
      }
      <section class="card">
        <h2>Membres ({{ members().length }})</h2>
        <ul class="members">
          @for (member of members(); track member.id) {
            <li>
              {{ member.firstName }} {{ member.lastName }}
              <span class="badge">{{ member.role }}</span>
              @if (member.id === p.owner.id) {
                <span class="badge badge-owner">propriétaire</span>
              }
            </li>
          }
        </ul>
      </section>
      <section class="card empty">
        <p>Le board Kanban arrive à l'étape suivante.</p>
      </section>
    } @else {
      <p class="muted">Chargement…</p>
    }
  `,
})
export class ProjectDetail implements OnInit {
  private readonly projectService = inject(ProjectService);

  readonly key = input.required<string>();

  protected readonly project = signal<Project | null>(null);
  protected readonly members = signal<User[]>([]);
  protected readonly error = signal<string | null>(null);

  ngOnInit(): void {
    // forkJoin lance les 2 requêtes en parallèle et attend les 2 réponses.
    forkJoin({
      project: this.projectService.findByKey(this.key()),
      members: this.projectService.findMembers(this.key()),
    }).subscribe({
      next: ({ project, members }) => {
        this.project.set(project);
        this.members.set(members);
      },
      error: (err: unknown) => this.error.set(errorMessage(err)),
    });
  }
}
