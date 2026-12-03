
import { Routes } from '@angular/router';

export const routes: Routes = [

  // ========================================
  // 1. Public Portfolio Layout
  // ========================================

  {
    path: '',

    loadComponent: () =>
      import('./layouts/public-layout/public-layout')
        .then(m => m.PublicLayout),

    children: [

      // ====================================
      // Home Page
      // ====================================

      {
        path: '',

        pathMatch: 'full',

        title: 'Home | Souvik Dutta - Java Full Stack Developer',

        loadComponent: () =>
          import('./features/home/home')
            .then(m => m.Home)
      }

    ]

  },


  // ========================================
  // 2. Temporary Fallback Route
  // ========================================

  {
    path: '**',

    redirectTo: ''

  }

];
