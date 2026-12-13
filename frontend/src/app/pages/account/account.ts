import { Component, inject } from '@angular/core';
import { DemoAuthService } from '../../core/auth/demo-auth.service';

@Component({
  selector: 'app-account-page',
  templateUrl: './account.html',
  styleUrl: './account.scss',
})
export class AccountPage {
  protected readonly auth = inject(DemoAuthService);
}
