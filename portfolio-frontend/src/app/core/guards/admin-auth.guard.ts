import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AdminSession } from '../services/admin-session';

export const authGuard: CanActivateFn = () =>
  inject(AdminSession).active() || inject(Router).createUrlTree(['/admin/login']);

export const guestGuard: CanActivateFn = () =>
  !inject(AdminSession).active() || inject(Router).createUrlTree(['/admin/dashboard']);
