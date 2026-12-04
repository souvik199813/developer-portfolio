import { Routes } from '@angular/router';

export const adminEntry: Routes = [{
  path: 'admin',
  loadChildren: () => import('./admin.routes').then(module => module.adminRoutes)
}];
