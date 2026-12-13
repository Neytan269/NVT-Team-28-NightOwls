import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

const API = 'http://localhost:8080/api';
export type UserRole = 'CUSTOMER' | 'ADMIN';
export type AccountStatus = 'ACTIVE' | 'PENDING_ACTIVATION' | 'SUSPENDED';
export interface SessionUser { id: string; firstName: string; lastName: string; email: string; role: UserRole; }
export interface LoginResponse { accessToken: string; tokenType: string; expiresInSeconds: number; user: SessionUser; }
export interface RegistrationResponse { email: string; activationToken: string; activationUrl: string; expiresAt: string; }
export interface ActivationResponse { email: string; message: string; }

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  readonly currentUser = signal<SessionUser | null>(this.readUser());

  login(email: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${API}/auth/login`, { email, password }).pipe(tap((result) => {
      sessionStorage.setItem('onlykicks-access-token', result.accessToken);
      sessionStorage.setItem('onlykicks-user', JSON.stringify(result.user));
      this.currentUser.set(result.user);
    }));
  }

  register(form: FormData): Observable<RegistrationResponse> {
    return this.http.post<RegistrationResponse>(`${API}/auth/register`, form);
  }

  activate(token: string): Observable<ActivationResponse> {
    return this.http.post<ActivationResponse>(`${API}/auth/activate`, { token });
  }

  logout(): void {
    sessionStorage.removeItem('onlykicks-access-token');
    sessionStorage.removeItem('onlykicks-user');
    this.currentUser.set(null);
  }

  private readUser(): SessionUser | null {
    try {
      const raw = sessionStorage.getItem('onlykicks-user');
      return raw ? JSON.parse(raw) as SessionUser : null;
    } catch { return null; }
  }
}
