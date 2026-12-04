import { inject, Injectable, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AdminStore } from './admin-store';

const key = 'portfolio-admin-demo-session';

@Injectable({ providedIn: 'root' })
export class AdminSession {
  private readonly router = inject(Router);
  private readonly store = inject(AdminStore);
  private readonly expires = signal(Number(localStorage.getItem(key)) || 0);
  private timer?: ReturnType<typeof setTimeout>;

  active(): boolean {
    const remaining = this.expires() - Date.now();
    if (remaining <= 0) return false;
    this.schedule(remaining);
    return true;
  }

  start(remember: boolean): void {
    const duration = remember ? 8 * 60 * 60 * 1000 : 30 * 60 * 1000;
    this.expires.set(Date.now() + duration);
    if (remember) localStorage.setItem(key, String(this.expires()));
    else localStorage.removeItem(key);
    this.schedule(duration);
    this.store.logAction('Login', 'Authentication', 'Demo session');
  }

  logout(): void {
    clearTimeout(this.timer);
    this.expires.set(0);
    localStorage.removeItem(key);
    this.store.logAction('Logout', 'Authentication', 'Demo session');
    void this.router.navigateByUrl('/admin/login');
  }

  private schedule(remaining: number): void {
    clearTimeout(this.timer);
    this.timer = setTimeout(() => this.logout(), remaining);
  }
}

export const authGuard: CanActivateFn = () =>
  inject(AdminSession).active() || inject(Router).createUrlTree(['/admin/login']);

export const guestGuard: CanActivateFn = () =>
  !inject(AdminSession).active() || inject(Router).createUrlTree(['/admin/dashboard']);
