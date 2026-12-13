import { Injectable, signal } from '@angular/core';

export type UserRole = 'CUSTOMER' | 'ADMIN';
export type AccountStatus = 'ACTIVE' | 'PENDING_ACTIVATION' | 'SUSPENDED';

export interface DemoUser {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  role: UserRole;
  status: AccountStatus;
  createdAt: string;
  password?: string;
  profileImageName?: string;
  mockCard?: string;
}

export interface SessionUser {
  id: string;
  firstName: string;
  lastName: string;
  email: string;
  role: UserRole;
}

export interface RegisterInput {
  firstName: string;
  lastName: string;
  email: string;
  password: string;
  profileImageName: string;
  mockCard: string;
}

interface PendingRegistration {
  token: string;
  expiresAt: number;
  user: DemoUser;
}

/** Frontend-only demo adapter; replace with the REST API in the backend integration step. */
@Injectable({ providedIn: 'root' })
export class DemoAuthService {
  private readonly seededUsers: DemoUser[] = [
    {
      id: 'demo-customer-001', firstName: 'Milan', lastName: 'Jovanović',
      email: 'kupac@onlykicks.demo', role: 'CUSTOMER', status: 'ACTIVE',
      createdAt: '2026-12-01T10:00:00.000Z', password: 'Kupac2026!', mockCard: '4242 4242 4242 4242',
    },
    {
      id: 'demo-admin-001', firstName: 'Ana', lastName: 'Administrator',
      email: 'admin@onlykicks.demo', role: 'ADMIN', status: 'ACTIVE',
      createdAt: '2026-12-01T09:00:00.000Z', password: 'Admin2026!', mockCard: '5555 5555 5555 4444',
    },
  ];

  private readonly registeredUsers: DemoUser[] = [];
  private pendingRegistration: PendingRegistration | null = null;
  readonly users = signal<DemoUser[]>([...this.seededUsers]);
  readonly currentUser = signal<SessionUser | null>(this.readSession());

  login(email: string, password: string): SessionUser {
    const normalizedEmail = email.trim().toLowerCase();
    const user = [...this.seededUsers, ...this.registeredUsers].find((candidate) => candidate.email === normalizedEmail);

    if (!user || user.password !== password) throw new Error('E-mail ili lozinka nisu ispravni.');
    if (user.status !== 'ACTIVE') throw new Error('Nalog još nije aktiviran. Otvori link prikazan nakon registracije.');

    const session: SessionUser = {
      id: user.id, firstName: user.firstName, lastName: user.lastName, email: user.email, role: user.role,
    };
    this.currentUser.set(session);
    sessionStorage.setItem('onlykicks-demo-session', JSON.stringify(session));
    return session;
  }

  logout(): void {
    this.currentUser.set(null);
    sessionStorage.removeItem('onlykicks-demo-session');
  }

  register(input: RegisterInput): string {
    const email = input.email.trim().toLowerCase();
    const allUsers = [
      ...this.seededUsers,
      ...this.registeredUsers,
      ...(this.pendingRegistration ? [this.pendingRegistration.user] : []),
    ];
    if (allUsers.some((user) => user.email === email)) throw new Error('Nalog sa ovom e-mail adresom već postoji.');

    const token = crypto.randomUUID();
    const user: DemoUser = {
      id: crypto.randomUUID(), firstName: input.firstName.trim(), lastName: input.lastName.trim(),
      email, role: 'CUSTOMER', status: 'PENDING_ACTIVATION', createdAt: new Date().toISOString(),
      password: input.password, profileImageName: input.profileImageName, mockCard: input.mockCard,
    };
    this.pendingRegistration = { token, expiresAt: Date.now() + 30 * 60 * 1000, user };
    return token;
  }

  activate(token: string): string {
    const pending = this.pendingRegistration;
    if (!pending || pending.token !== token || pending.expiresAt <= Date.now()) {
      this.pendingRegistration = null;
      throw new Error('Aktivacioni link nije važeći ili je istekao. Registruj se ponovo.');
    }

    const activatedUser: DemoUser = { ...pending.user, status: 'ACTIVE' };
    this.registeredUsers.push(activatedUser);
    this.pendingRegistration = null;
    this.users.set([...this.seededUsers, ...this.registeredUsers]);
    return activatedUser.email;
  }

  private readSession(): SessionUser | null {
    try {
      const raw = sessionStorage.getItem('onlykicks-demo-session');
      return raw ? JSON.parse(raw) as SessionUser : null;
    } catch {
      return null;
    }
  }
}
