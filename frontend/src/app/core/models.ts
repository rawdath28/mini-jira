// Types TypeScript qui correspondent EXACTEMENT aux DTO renvoyés par le backend.
// Si le backend change un champ, le compilateur nous signale tous les endroits à corriger.

export type Role = 'ADMIN' | 'MANAGER' | 'MEMBER';

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: Role;
  createdAt: string;
}

export interface AuthResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

export interface Project {
  id: number;
  key: string;
  name: string;
  description: string | null;
  owner: User;
  createdAt: string;
}

export interface CreateProjectRequest {
  key: string;
  name: string;
  description?: string;
}

/** Format d'erreur standard renvoyé par le backend (ProblemDetail, RFC 9457). */
export interface ApiError {
  status: number;
  title: string;
  detail: string;
  errors?: Record<string, string>;
}

// --- Tickets ---

export type TicketType = 'STORY' | 'TASK' | 'BUG';
export type TicketStatus = 'TODO' | 'IN_PROGRESS' | 'IN_REVIEW' | 'DONE';
export type Priority = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export interface Ticket {
  id: number;
  key: string; // ex : "MJ-12"
  projectKey: string;
  number: number;
  type: TicketType;
  title: string;
  description: string | null;
  status: TicketStatus;
  priority: Priority;
  reporter: User;
  assignee: User | null;
  /** Statuts autorisés depuis le statut actuel : c'est le BACKEND qui décide. */
  allowedTransitions: TicketStatus[];
  createdAt: string;
  updatedAt: string;
}

export interface CreateTicketRequest {
  type: TicketType;
  title: string;
  description?: string;
  priority?: Priority;
  assigneeId?: number | null;
}

export interface UpdateTicketRequest {
  type: TicketType;
  title: string;
  description?: string;
  priority: Priority;
}

export interface Comment {
  id: number;
  ticketKey: string;
  author: User;
  content: string;
  edited: boolean;
  createdAt: string;
  updatedAt: string;
}

// Libellés affichés à l'écran (le backend parle en codes, l'interface en français).
export const STATUS_LABELS: Record<TicketStatus, string> = {
  TODO: 'À faire',
  IN_PROGRESS: 'En cours',
  IN_REVIEW: 'En revue',
  DONE: 'Terminé',
};
export const TYPE_LABELS: Record<TicketType, string> = { STORY: 'Story', TASK: 'Tâche', BUG: 'Bug' };
export const PRIORITY_LABELS: Record<Priority, string> = {
  LOW: 'Basse',
  MEDIUM: 'Moyenne',
  HIGH: 'Haute',
  CRITICAL: 'Critique',
};
export const STATUSES: TicketStatus[] = ['TODO', 'IN_PROGRESS', 'IN_REVIEW', 'DONE'];
export const TYPES: TicketType[] = ['STORY', 'TASK', 'BUG'];
export const PRIORITIES: Priority[] = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];
