import { DatePipe, NgClass } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { DemoAuthService, UserRole, AccountStatus } from '../../core/auth/demo-auth.service';

@Component({
  selector: 'app-admin-user-search-page',
  imports: [DatePipe, NgClass],
  templateUrl: './admin-user-search.html',
  styleUrl: './admin-user-search.scss',
})
export class AdminUserSearchPage {
  protected readonly auth = inject(DemoAuthService);
  protected readonly query = signal('');
  protected readonly roleFilter = signal<'ALL' | UserRole>('ALL');
  protected readonly statusFilter = signal<'ALL' | AccountStatus>('ALL');
  protected readonly currentPage = signal(1);
  protected readonly pageSize = 6;

  protected readonly filteredUsers = computed(() => {
    const query = this.query().trim().toLocaleLowerCase('sr-Latn');
    return this.auth.users().filter((user) => {
      const searchable = `${user.firstName} ${user.lastName} ${user.email}`.toLocaleLowerCase('sr-Latn');
      const matchesQuery = !query || searchable.includes(query);
      const matchesRole = this.roleFilter() === 'ALL' || user.role === this.roleFilter();
      const matchesStatus = this.statusFilter() === 'ALL' || user.status === this.statusFilter();
      return matchesQuery && matchesRole && matchesStatus;
    });
  });

  protected readonly totalPages = computed(() => Math.max(1, Math.ceil(this.filteredUsers().length / this.pageSize)));
  protected readonly visibleUsers = computed(() => {
    const start = (this.currentPage() - 1) * this.pageSize;
    return this.filteredUsers().slice(start, start + this.pageSize);
  });
  protected readonly resultStart = computed(() => this.filteredUsers().length === 0 ? 0 : (this.currentPage() - 1) * this.pageSize + 1);
  protected readonly resultEnd = computed(() => Math.min(this.currentPage() * this.pageSize, this.filteredUsers().length));

  protected updateQuery(value: string): void { this.query.set(value); this.currentPage.set(1); }
  protected updateRole(value: string): void { this.roleFilter.set(value as 'ALL' | UserRole); this.currentPage.set(1); }
  protected updateStatus(value: string): void { this.statusFilter.set(value as 'ALL' | AccountStatus); this.currentPage.set(1); }
  protected previousPage(): void { this.currentPage.update((page) => Math.max(1, page - 1)); }
  protected nextPage(): void { this.currentPage.update((page) => Math.min(this.totalPages(), page + 1)); }
  protected initials(firstName: string, lastName: string): string { return `${firstName.charAt(0)}${lastName.charAt(0)}`.toLocaleUpperCase('sr-Latn'); }
}
