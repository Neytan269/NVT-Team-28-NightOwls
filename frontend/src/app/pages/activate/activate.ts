import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { DemoAuthService } from '../../core/auth/demo-auth.service';

@Component({
  selector: 'app-activate-page',
  imports: [RouterLink],
  templateUrl: './activate.html',
  styleUrl: './activate.scss',
})
export class ActivatePage {
  private readonly auth = inject(DemoAuthService);
  private readonly route = inject(ActivatedRoute);
  protected readonly activatedEmail = signal('');
  protected readonly error = signal('');

  protected activate(): void {
    this.error.set('');
    try {
      this.activatedEmail.set(this.auth.activate(this.route.snapshot.paramMap.get('token') ?? ''));
    } catch (error) {
      this.error.set(error instanceof Error ? error.message : 'Aktivacija trenutno nije uspela.');
    }
  }
}
