import { Routes } from '@angular/router';
import { adminGuard, authGuard, guestGuard } from './core/auth/auth.guards';

export const routes: Routes = [
  { path: 'login', canActivate: [guestGuard], loadComponent: () => import('./pages/login/login').then((m) => m.LoginPage) },
  { path: 'register', canActivate: [guestGuard], loadComponent: () => import('./pages/register/register').then((m) => m.RegisterPage) },
  { path: 'activate/:token', canActivate: [guestGuard], loadComponent: () => import('./pages/activate/activate').then((m) => m.ActivatePage) },
  { path: 'admin/users', canActivate: [adminGuard], loadComponent: () => import('./pages/admin-user-search/admin-user-search').then((m) => m.AdminUserSearchPage) },
  { path: 'account', canActivate: [authGuard], loadComponent: () => import('./pages/account/account').then((m) => m.AccountPage) },
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  { path: '**', redirectTo: 'login' },
];
