import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-login-page',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class LoginPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly error = signal('');
  protected readonly showPassword = signal(false);

  protected readonly form = new FormGroup({
    email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
  });

  protected fillDemo(email: string, password: string): void {
    this.form.setValue({ email, password });
    this.error.set('');
  }

  protected submit(): void {
    this.error.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.auth.login(this.form.controls.email.value, this.form.controls.password.value).subscribe({
      next: ({ user }) => void this.router.navigateByUrl(user.role === 'ADMIN' ? '/admin/users' : '/account'),
      error: (error: { error?: { message?: string } }) => this.error.set(error.error?.message ?? 'Prijava trenutno nije uspela.'),
    });
  }
}
