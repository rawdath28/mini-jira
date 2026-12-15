import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { CreateProjectRequest, Project, User } from './models';

/**
 * Appels HTTP vers /api/projects. Les URL commencent par "/api" :
 * - en développement, le proxy d'Angular (proxy.conf.json) les envoie au backend ;
 * - en production, ce sera le serveur web (nginx) qui le fera.
 */
@Injectable({ providedIn: 'root' })
export class ProjectService {
  private readonly http = inject(HttpClient);

  findAll(): Observable<Project[]> {
    return this.http.get<Project[]>('/api/projects');
  }

  findByKey(key: string): Observable<Project> {
    return this.http.get<Project>(`/api/projects/${key}`);
  }

  create(request: CreateProjectRequest): Observable<Project> {
    return this.http.post<Project>('/api/projects', request);
  }

  findMembers(key: string): Observable<User[]> {
    return this.http.get<User[]>(`/api/projects/${key}/members`);
  }
}
