import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Comment, CreateTicketRequest, Ticket, TicketStatus, UpdateTicketRequest } from './models';

/** Appels HTTP pour les tickets et leurs commentaires. */
@Injectable({ providedIn: 'root' })
export class TicketService {
  private readonly http = inject(HttpClient);

  findByProject(projectKey: string): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`/api/projects/${projectKey}/tickets`);
  }

  findByKey(ticketKey: string): Observable<Ticket> {
    return this.http.get<Ticket>(`/api/tickets/${ticketKey}`);
  }

  create(projectKey: string, request: CreateTicketRequest): Observable<Ticket> {
    return this.http.post<Ticket>(`/api/projects/${projectKey}/tickets`, request);
  }

  update(ticketKey: string, request: UpdateTicketRequest): Observable<Ticket> {
    return this.http.put<Ticket>(`/api/tickets/${ticketKey}`, request);
  }

  changeStatus(ticketKey: string, status: TicketStatus): Observable<Ticket> {
    return this.http.patch<Ticket>(`/api/tickets/${ticketKey}/status`, { status });
  }

  assign(ticketKey: string, assigneeId: number | null): Observable<Ticket> {
    return this.http.patch<Ticket>(`/api/tickets/${ticketKey}/assignee`, { assigneeId });
  }

  delete(ticketKey: string): Observable<void> {
    return this.http.delete<void>(`/api/tickets/${ticketKey}`);
  }

  // --- Commentaires ---

  findComments(ticketKey: string): Observable<Comment[]> {
    return this.http.get<Comment[]>(`/api/tickets/${ticketKey}/comments`);
  }

  addComment(ticketKey: string, content: string): Observable<Comment> {
    return this.http.post<Comment>(`/api/tickets/${ticketKey}/comments`, { content });
  }

  updateComment(id: number, content: string): Observable<Comment> {
    return this.http.put<Comment>(`/api/comments/${id}`, { content });
  }

  deleteComment(id: number): Observable<void> {
    return this.http.delete<void>(`/api/comments/${id}`);
  }
}
