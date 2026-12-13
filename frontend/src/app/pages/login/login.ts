import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { DemoAuthService } from '../../core/auth/demo-auth.service';

@Component({
  selector: 'app-login-page',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.scss',
})
export class LoginPage {
  private readonly auth = inject(DemoAuthService);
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

    try {
      const user = this.auth.login(this.form.controls.email.value, this.form.controls.password.value);
      void this.router.navigateByUrl(user.role === 'ADMIN' ? '/admin/users' : '/account');
    } catch (error) {
      this.error.set(error instanceof Error ? error.message : 'Prijava trenutno nije uspela.');
    }
  }
}
