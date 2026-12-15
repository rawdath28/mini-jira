import { CdkDrag, CdkDragDrop, CdkDropList, CdkDropListGroup } from '@angular/cdk/drag-drop';
import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { errorMessage } from '../../core/error-message';
import {
  Priority,
  PRIORITIES,
  PRIORITY_LABELS,
  Project,
  STATUS_LABELS,
  STATUSES,
  Ticket,
  TicketStatus,
  TicketType,
  TYPE_LABELS,
  TYPES,
  User,
} from '../../core/models';
import { ProjectService } from '../../core/project.service';
import { TicketService } from '../../core/ticket.service';
import { BackButton } from '../../layout/back-button';

/**
 * Le board Kanban d'un projet : 4 colonnes (une par statut), glisser-déposer
 * avec le CDK d'Angular, création de ticket, filtres et gestion des membres.
 */
@Component({
  selector: 'app-board',
  imports: [BackButton, ReactiveFormsModule, FormsModule, CdkDropListGroup, CdkDropList, CdkDrag],
  templateUrl: './board.html',
})
export class Board implements OnInit {
  private readonly projectService = inject(ProjectService);
  private readonly ticketService = inject(TicketService);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);

  /** La clé du projet, lue dans l'URL /projects/:key. */
  readonly key = input.required<string>();

  protected readonly statuses = STATUSES;
  protected readonly types = TYPES;
  protected readonly priorities = PRIORITIES;
  protected readonly statusLabels = STATUS_LABELS;
  protected readonly typeLabels = TYPE_LABELS;
  protected readonly priorityLabels = PRIORITY_LABELS;

  protected readonly project = signal<Project | null>(null);
  protected readonly members = signal<User[]>([]);
  protected readonly tickets = signal<Ticket[]>([]);
  protected readonly error = signal<string | null>(null);
  protected readonly toast = signal<string | null>(null);

  // Filtres
  protected readonly onlyMine = signal(false);
  protected readonly typeFilter = signal<TicketType | ''>('');

  // Création de ticket
  protected readonly showForm = signal(false);
  protected readonly saving = signal(false);
  protected readonly form = this.fb.nonNullable.group({
    type: ['TASK' as TicketType, Validators.required],
    title: ['', [Validators.required, Validators.maxLength(200)]],
    description: ['', Validators.maxLength(10000)],
    priority: ['MEDIUM' as Priority, Validators.required],
    assigneeId: [''],
  });

  // Membres
  protected readonly showMembers = signal(false);
  protected readonly allUsers = signal<User[]>([]);
  protected selectedUserId = '';

  /** Le propriétaire du projet ou un ADMIN peuvent gérer les membres. */
  protected readonly canManage = computed(() => {
    const user = this.auth.currentUser();
    const project = this.project();
    return !!user && !!project && (user.role === 'ADMIN' || project.owner.id === user.id);
  });

  /** Utilisateurs qui ne sont pas encore membres (pour la liste "ajouter"). */
  protected readonly candidates = computed(() => {
    const memberIds = new Set(this.members().map((m) => m.id));
    return this.allUsers().filter((u) => !memberIds.has(u.id));
  });

  /**
   * Les tickets rangés par colonne, avec les filtres appliqués.
   * computed() se recalcule tout seul dès que tickets, onlyMine ou typeFilter changent.
   */
  protected readonly columns = computed(() => {
    const me = this.auth.currentUser()?.id;
    const visible = this.tickets().filter(
      (t) =>
        (!this.onlyMine() || t.assignee?.id === me) &&
        (!this.typeFilter() || t.type === this.typeFilter()),
    );
    const byStatus: Record<TicketStatus, Ticket[]> = { TODO: [], IN_PROGRESS: [], IN_REVIEW: [], DONE: [] };
    for (const ticket of visible) {
      byStatus[ticket.status].push(ticket);
    }
    return byStatus;
  });

  ngOnInit(): void {
    forkJoin({
      project: this.projectService.findByKey(this.key()),
      members: this.projectService.findMembers(this.key()),
      tickets: this.ticketService.findByProject(this.key()),
    }).subscribe({
      next: ({ project, members, tickets }) => {
        this.project.set(project);
        this.members.set(members);
        this.tickets.set(tickets);
      },
      error: (err: unknown) => this.error.set(errorMessage(err)),
    });
  }

  /**
   * Autorise (ou non) le dépôt d'une carte dans une colonne.
   * On réutilise allowedTransitions renvoyé par le backend : la règle métier
   * n'est écrite qu'à UN seul endroit (TicketStatus.java), le front l'applique.
   */
  protected canDropInto(status: TicketStatus) {
    return (drag: CdkDrag<Ticket>) => drag.data.status === status || drag.data.allowedTransitions.includes(status);
  }

  /** Vrai pendant un glisser-déposer : le "clic" qui termine un drag ne doit pas ouvrir le ticket. */
  protected dragging = false;

  protected open(ticket: Ticket): void {
    if (this.dragging) {
      return;
    }
    this.router.navigate(['/tickets', ticket.key]);
  }

  /** On attend la fin du "clic" qui suit le dépôt avant de réautoriser l'ouverture. */
  protected endDrag(): void {
    setTimeout(() => (this.dragging = false));
  }

  protected drop(event: CdkDragDrop<TicketStatus, TicketStatus, Ticket>): void {
    const ticket = event.item.data;
    const target = event.container.data;
    // Même colonne, ou carte lâchée en dehors d'une colonne autorisée : on ne change rien.
    if (ticket.status === target || !event.isPointerOverContainer) {
      return;
    }
    // Mise à jour "optimiste" : on déplace la carte tout de suite pour que
    // l'interface soit fluide, puis on annule si le serveur refuse.
    const previous = ticket;
    this.replaceTicket({ ...ticket, status: target });
    this.ticketService.changeStatus(ticket.key, target).subscribe({
      next: (updated) => this.replaceTicket(updated),
      error: (err: unknown) => {
        this.replaceTicket(previous);
        this.showToast(errorMessage(err));
      },
    });
  }

  protected createTicket(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const value = this.form.getRawValue();
    this.ticketService
      .create(this.key(), {
        type: value.type,
        title: value.title,
        description: value.description || undefined,
        priority: value.priority,
        assigneeId: value.assigneeId ? Number(value.assigneeId) : null,
      })
      .subscribe({
        next: (ticket) => {
          this.tickets.update((list) => [...list, ticket]);
          this.form.reset();
          this.showForm.set(false);
          this.saving.set(false);
        },
        error: (err: unknown) => {
          this.showToast(errorMessage(err));
          this.saving.set(false);
        },
      });
  }

  protected toggleMembers(): void {
    this.showMembers.update((v) => !v);
    if (this.showMembers() && this.canManage() && this.allUsers().length === 0) {
      this.projectService.findAllUsers().subscribe((users) => this.allUsers.set(users));
    }
  }

  protected addMember(): void {
    if (!this.selectedUserId) {
      return;
    }
    this.projectService.addMember(this.key(), Number(this.selectedUserId)).subscribe({
      next: (members) => {
        this.members.set(members);
        this.selectedUserId = '';
      },
      error: (err: unknown) => this.showToast(errorMessage(err)),
    });
  }

  protected removeMember(user: User): void {
    this.projectService.removeMember(this.key(), user.id).subscribe({
      next: () => this.members.update((list) => list.filter((m) => m.id !== user.id)),
      error: (err: unknown) => this.showToast(errorMessage(err)),
    });
  }

  protected initials(user: User): string {
    return (user.firstName[0] + user.lastName[0]).toUpperCase();
  }

  private replaceTicket(updated: Ticket): void {
    this.tickets.update((list) => list.map((t) => (t.id === updated.id ? updated : t)));
  }

  private showToast(message: string): void {
    this.toast.set(message);
    setTimeout(() => this.toast.set(null), 4000);
  }
}
