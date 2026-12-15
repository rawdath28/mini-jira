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
