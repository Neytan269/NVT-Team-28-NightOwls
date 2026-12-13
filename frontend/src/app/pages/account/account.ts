import { Component, inject } from '@angular/core';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-account-page',
  templateUrl: './account.html',
  styleUrl: './account.scss',
})
export class AccountPage {
  protected readonly auth = inject(AuthService);
}
