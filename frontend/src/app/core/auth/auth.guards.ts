import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { DemoAuthService } from './demo-auth.service';

export const guestGuard: CanActivateFn = () => {
  const auth = inject(DemoAuthService);
  const router = inject(Router);
  if (!auth.currentUser()) return true;
  return router.createUrlTree([auth.currentUser()?.role === 'ADMIN' ? '/admin/users' : '/account']);
};

export const authGuard: CanActivateFn = () => {
  const auth = inject(DemoAuthService);
  return auth.currentUser() ? true : inject(Router).createUrlTree(['/login']);
};

export const adminGuard: CanActivateFn = () => {
  const auth = inject(DemoAuthService);
  const router = inject(Router);
  return auth.currentUser()?.role === 'ADMIN'
    ? true
    : router.createUrlTree([auth.currentUser() ? '/account' : '/login']);
};
