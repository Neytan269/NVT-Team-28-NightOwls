import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-activate-page',
  imports: [RouterLink],
  templateUrl: './activate.html',
  styleUrl: './activate.scss',
})
export class ActivatePage {
  private readonly auth = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  protected readonly activatedEmail = signal('');
  protected readonly error = signal('');

  protected activate(): void {
    this.error.set('');
    this.auth.activate(this.route.snapshot.paramMap.get('token') ?? '').subscribe({
      next: (response) => this.activatedEmail.set(response.email),
      error: (error: { error?: { message?: string } }) => this.error.set(error.error?.message ?? 'Aktivacija trenutno nije uspela.'),
    });
  }
}
