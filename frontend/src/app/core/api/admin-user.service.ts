import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AccountStatus, UserRole } from '../auth/auth.service';

export interface AdminUser { id: string; firstName: string; lastName: string; email: string; role: UserRole; status: AccountStatus; createdAt: string; }
export interface PagedResponse<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; }

@Injectable({ providedIn: 'root' })
export class AdminUserService {
  private readonly http = inject(HttpClient);
  search(filters: { q: string; role: UserRole | null; status: AccountStatus | null; page: number; size: number }): Observable<PagedResponse<AdminUser>> {
    let params = new HttpParams().set('page', filters.page).set('size', filters.size);
    if (filters.q.trim()) params = params.set('q', filters.q.trim());
    if (filters.role) params = params.set('role', filters.role);
    if (filters.status) params = params.set('status', filters.status);
    return this.http.get<PagedResponse<AdminUser>>('http://localhost:8080/api/admin/users', { params });
  }
}
