import { Component, OnDestroy, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-register-page',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.scss',
})
export class RegisterPage implements OnDestroy {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  protected readonly error = signal('');
  protected readonly imageName = signal('');
  protected readonly imagePreview = signal<string | null>(null);
  protected readonly showPassword = signal(false);
  private selectedImage: File | null = null;

  protected readonly form = new FormGroup({
    firstName: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(80)] }),
    lastName: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.maxLength(80)] }),
    email: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.email, Validators.maxLength(254)] }),
    password: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.minLength(8)] }),
    passwordConfirm: new FormControl('', { nonNullable: true, validators: [Validators.required] }),
    mockCard: new FormControl('', { nonNullable: true, validators: [Validators.required, Validators.pattern(/^[0-9 -]{12,23}$/)] }),
  });

  protected onImageChange(event: Event): void {
    this.error.set('');
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    if (!file) return;
    if (file.type !== 'image/jpeg' && file.type !== 'image/png') {
      this.error.set('Profilna slika mora biti JPG ili PNG.');
      input.value = '';
      return;
    }
    if (file.size > 5 * 1024 * 1024) {
      this.error.set('Slika može biti veličine do 5 MB.');
      input.value = '';
      return;
    }
    if (this.imagePreview()) URL.revokeObjectURL(this.imagePreview()!);
    this.selectedImage = file;
    this.imageName.set(file.name);
    this.imagePreview.set(URL.createObjectURL(file));
  }

  protected submit(): void {
    this.error.set('');
    if (this.form.invalid || !this.selectedImage) {
      this.form.markAllAsTouched();
      if (!this.selectedImage) this.error.set('Dodaj profilnu sliku da bi nastavio.');
      return;
    }
    const value = this.form.getRawValue();
    if (value.password !== value.passwordConfirm) {
      this.error.set('Lozinke se ne poklapaju.');
      return;
    }

    const request = new FormData();
    request.append('firstName', value.firstName);
    request.append('lastName', value.lastName);
    request.append('email', value.email);
    request.append('password', value.password);
    request.append('mockCardNumber', value.mockCard);
    request.append('profileImage', this.selectedImage);
    this.auth.register(request).subscribe({
      next: (response) => void this.router.navigate(['/activate', response.activationToken]),
      error: (error: { error?: { message?: string } }) => this.error.set(error.error?.message ?? 'Registracija trenutno nije uspela.'),
    });
  }

  ngOnDestroy(): void {
    const preview = this.imagePreview();
    if (preview) URL.revokeObjectURL(preview);
  }
}
