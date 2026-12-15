import { DatePipe } from '@angular/common';
import { Component, computed, inject, input, OnInit, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin, switchMap } from 'rxjs';
import { AuthService } from '../../core/auth.service';
import { errorMessage } from '../../core/error-message';
import {
  Comment,
  Priority,
  PRIORITIES,
  PRIORITY_LABELS,
  STATUS_LABELS,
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

/** Détail d'un ticket : modification, statut, assignation, suppression et commentaires. */
@Component({
  selector: 'app-ticket-detail',
  imports: [BackButton, ReactiveFormsModule, FormsModule, DatePipe],
  templateUrl: './ticket-detail.html',
})
export class TicketDetail implements OnInit {
  private readonly ticketService = inject(TicketService);
  private readonly projectService = inject(ProjectService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  protected readonly auth = inject(AuthService);

  /** La clé du ticket, lue dans l'URL /tickets/:ticketKey. */
  readonly ticketKey = input.required<string>();

  protected readonly types = TYPES;
  protected readonly priorities = PRIORITIES;
  protected readonly statusLabels = STATUS_LABELS;
  protected readonly typeLabels = TYPE_LABELS;
  protected readonly priorityLabels = PRIORITY_LABELS;

  protected readonly ticket = signal<Ticket | null>(null);
  protected readonly members = signal<User[]>([]);
  protected readonly comments = signal<Comment[]>([]);
  protected readonly error = signal<string | null>(null);
  protected readonly actionError = signal<string | null>(null);
  protected readonly editing = signal(false);

  // Commentaires
  protected newComment = '';
  protected readonly editingCommentId = signal<number | null>(null);
  protected editedContent = '';

  protected readonly form = this.fb.nonNullable.group({
    type: ['TASK' as TicketType, Validators.required],
    title: ['', [Validators.required, Validators.maxLength(200)]],
    description: ['', Validators.maxLength(10000)],
    priority: ['MEDIUM' as Priority, Validators.required],
  });

  /** Même règle que le backend : supprimer = auteur du ticket ou ADMIN. */
  protected readonly canDelete = computed(() => {
    const user = this.auth.currentUser();
    const ticket = this.ticket();
    return !!user && !!ticket && (user.role === 'ADMIN' || ticket.reporter.id === user.id);
  });

  ngOnInit(): void {
    // switchMap : on charge d'abord le ticket, PUIS (grâce à sa projectKey)
    // les membres du projet et les commentaires, en parallèle.
    this.ticketService
      .findByKey(this.ticketKey())
      .pipe(
        switchMap((ticket) => {
          this.ticket.set(ticket);
          return forkJoin({
            members: this.projectService.findMembers(ticket.projectKey),
            comments: this.ticketService.findComments(ticket.key),
          });
        }),
      )
      .subscribe({
        next: ({ members, comments }) => {
          this.members.set(members);
          this.comments.set(comments);
        },
        error: (err: unknown) => this.error.set(errorMessage(err)),
      });
  }

  // --- Ticket ---

  protected startEdit(ticket: Ticket): void {
    this.form.setValue({
      type: ticket.type,
      title: ticket.title,
      description: ticket.description ?? '',
      priority: ticket.priority,
    });
    this.editing.set(true);
  }

  protected save(ticket: Ticket): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const value = this.form.getRawValue();
    this.ticketService.update(ticket.key, { ...value, description: value.description || undefined }).subscribe({
      next: (updated) => {
        this.ticket.set(updated);
        this.editing.set(false);
      },
      error: (err: unknown) => this.actionError.set(errorMessage(err)),
    });
  }

  protected changeStatus(ticket: Ticket, status: TicketStatus): void {
    this.ticketService.changeStatus(ticket.key, status).subscribe({
      next: (updated) => this.ticket.set(updated),
      error: (err: unknown) => this.actionError.set(errorMessage(err)),
    });
  }

  protected assign(ticket: Ticket, assigneeId: string): void {
    this.ticketService.assign(ticket.key, assigneeId ? Number(assigneeId) : null).subscribe({
      next: (updated) => this.ticket.set(updated),
      error: (err: unknown) => this.actionError.set(errorMessage(err)),
    });
  }

  protected remove(ticket: Ticket): void {
    // confirm() : simple et suffisant pour un MVP.
    if (!confirm(`Supprimer définitivement ${ticket.key} ?`)) {
      return;
    }
    this.ticketService.delete(ticket.key).subscribe({
      next: () => this.router.navigate(['/projects', ticket.projectKey]),
      error: (err: unknown) => this.actionError.set(errorMessage(err)),
    });
  }

  // --- Commentaires ---

  protected addComment(ticket: Ticket): void {
    const content = this.newComment.trim();
    if (!content) {
      return;
    }
    this.ticketService.addComment(ticket.key, content).subscribe({
      next: (comment) => {
        this.comments.update((list) => [...list, comment]);
        this.newComment = '';
      },
      error: (err: unknown) => this.actionError.set(errorMessage(err)),
    });
  }

  protected startEditComment(comment: Comment): void {
    this.editingCommentId.set(comment.id);
    this.editedContent = comment.content;
  }

  protected saveComment(comment: Comment): void {
    const content = this.editedContent.trim();
    if (!content) {
      return;
    }
    this.ticketService.updateComment(comment.id, content).subscribe({
      next: (updated) => {
        this.comments.update((list) => list.map((c) => (c.id === updated.id ? updated : c)));
        this.editingCommentId.set(null);
      },
      error: (err: unknown) => this.actionError.set(errorMessage(err)),
    });
  }

  protected deleteComment(comment: Comment): void {
    this.ticketService.deleteComment(comment.id).subscribe({
      next: () => this.comments.update((list) => list.filter((c) => c.id !== comment.id)),
      error: (err: unknown) => this.actionError.set(errorMessage(err)),
    });
  }

  protected isMine(comment: Comment): boolean {
    return comment.author.id === this.auth.currentUser()?.id;
  }

  protected initials(user: User): string {
    return (user.firstName[0] + user.lastName[0]).toUpperCase();
  }
}
