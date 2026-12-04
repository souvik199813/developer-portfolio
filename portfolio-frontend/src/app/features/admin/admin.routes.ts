import { inject } from '@angular/core';
import { Routes } from '@angular/router';
import type { AdminEditor } from './admin-editor';
import { contentModules, Module } from './admin-schema';
import { authGuard, guestGuard } from '../../core/guards/admin-auth.guard';
import { AdminSession } from '../../core/services/admin-session';

const editor = () => import('./admin-editor').then(module => module.AdminEditor);
const list = () => import('./admin-records').then(module => module.AdminRecords);
const overview = () => import('./admin-overview').then(module => module.AdminOverview);
const auth = () => import('../auth/admin-auth').then(module => module.AdminAuth);
const canLeave = (component: AdminEditor) => !inject(AdminSession).active() || component.canLeave();
const noIndex = { robots: 'noindex, nofollow' };

const contentRoutes: Routes = (Object.keys(contentModules) as Module[]).map(module => {
  const title = contentModules[module] + ' | Portfolio Admin';
  const data = { ...noIndex, module };
  if (module === 'profile' || module === 'settings') return { path: module, title, data, loadComponent: editor, canDeactivate: [canLeave] };
  const children: Routes = [{ path: '', pathMatch: 'full', title, data, loadComponent: list }];
  if (module === 'messages') children.push({ path: ':id', title, data, loadComponent: editor });
  else children.push(
    { path: 'new', title, data, loadComponent: editor, canDeactivate: [canLeave] },
    { path: ':id/edit', title, data, loadComponent: editor, canDeactivate: [canLeave] }
  );
  return { path: module, children };
});

export const adminRoutes: Routes = [
  { path: 'login', title: 'Admin login', data: { ...noIndex, mode: 'login' }, canActivate: [guestGuard], loadComponent: auth },
  { path: 'forgot-password', title: 'Recover password', data: { ...noIndex, mode: 'forgot' }, canActivate: [guestGuard], loadComponent: auth },
  { path: 'reset-password', title: 'Reset password', data: { ...noIndex, mode: 'reset' }, canActivate: [guestGuard], loadComponent: auth },
  {
    path: '', canActivate: [authGuard], canActivateChild: [authGuard], data: noIndex,
    loadComponent: () => import('../../layouts/admin-layout/admin-layout').then(module => module.AdminLayout),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      { path: 'dashboard', title: 'Portfolio Admin', data: { ...noIndex, view: 'dashboard' }, loadComponent: overview },
      ...contentRoutes,
      { path: 'analytics', title: 'Portfolio Analytics', data: { ...noIndex, view: 'analytics' }, loadComponent: overview },
      { path: 'activity-logs', title: 'Admin Activity', data: { ...noIndex, view: 'activity' }, loadComponent: overview },
      { path: 'change-password', title: 'Change password', data: { ...noIndex, mode: 'change' }, loadComponent: auth },
      { path: 'forbidden', title: 'Access denied', data: { ...noIndex, view: 'forbidden' }, loadComponent: overview },
      { path: '**', title: 'Admin page not found', data: { ...noIndex, view: 'missing' }, loadComponent: overview }
    ]
  }
];
