import { DatePipe, NgClass } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { AdminUser, AdminUserService } from '../../core/api/admin-user.service';
import { AccountStatus, UserRole } from '../../core/auth/auth.service';

@Component({
  selector: 'app-admin-user-search-page',
  imports: [DatePipe, NgClass],
  templateUrl: './admin-user-search.html',
  styleUrl: './admin-user-search.scss',
})
export class AdminUserSearchPage implements OnInit {
  private readonly api = inject(AdminUserService);
  protected readonly query = signal('');
  protected readonly roleFilter = signal<'ALL' | UserRole>('ALL');
  protected readonly statusFilter = signal<'ALL' | AccountStatus>('ALL');
  protected readonly currentPage = signal(1);
  protected readonly pageSize = 6;
  protected readonly users = signal<AdminUser[]>([]);
  protected readonly totalElements = signal(0);
  protected readonly totalPages = signal(1);
  protected readonly loading = signal(false);
  protected readonly error = signal('');
  protected readonly resultStart = signal(0);
  protected readonly resultEnd = signal(0);

  ngOnInit(): void { this.loadUsers(); }
  protected updateQuery(value: string): void { this.query.set(value); this.currentPage.set(1); this.loadUsers(); }
  protected updateRole(value: string): void { this.roleFilter.set(value as 'ALL' | UserRole); this.currentPage.set(1); this.loadUsers(); }
  protected updateStatus(value: string): void { this.statusFilter.set(value as 'ALL' | AccountStatus); this.currentPage.set(1); this.loadUsers(); }
  protected previousPage(): void { if (this.currentPage() > 1) { this.currentPage.update((page) => page - 1); this.loadUsers(); } }
  protected nextPage(): void { if (this.currentPage() < this.totalPages()) { this.currentPage.update((page) => page + 1); this.loadUsers(); } }
  protected initials(firstName: string, lastName: string): string { return `${firstName.charAt(0)}${lastName.charAt(0)}`.toLocaleUpperCase('sr-Latn'); }

  private loadUsers(): void {
    this.loading.set(true); this.error.set('');
    this.api.search({
      q: this.query(), role: this.roleFilter() === 'ALL' ? null : this.roleFilter() as UserRole,
      status: this.statusFilter() === 'ALL' ? null : this.statusFilter() as AccountStatus, page: this.currentPage() - 1, size: this.pageSize,
    }).subscribe({
      next: (page) => {
        this.users.set(page.content); this.totalElements.set(page.totalElements); this.totalPages.set(Math.max(1, page.totalPages));
        this.resultStart.set(page.totalElements === 0 ? 0 : page.page * page.size + 1);
        this.resultEnd.set(page.page * page.size + page.content.length); this.loading.set(false);
      },
      error: (failure: { error?: { message?: string } }) => {
        this.users.set([]); this.totalElements.set(0); this.resultStart.set(0); this.resultEnd.set(0);
        this.error.set(failure.error?.message ?? 'Pretraga trenutno nije uspela.'); this.loading.set(false);
      },
    });
  }
}
