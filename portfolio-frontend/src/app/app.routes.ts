import { inject, isDevMode } from '@angular/core';
import { Routes, ResolveFn } from '@angular/router';
import { map } from 'rxjs';
import { adminEntry } from './features/admin/admin-entry';
import { PortfolioContentService } from './core/services/portfolio-content';

const projectTitle: ResolveFn<string> = route => inject(PortfolioContentService).getProject(route.paramMap.get('id') ?? '').pipe(map(item => `${item?.title ?? 'Project not found'} | Souvik Dutta`));
const projectRobots: ResolveFn<string> = route => inject(PortfolioContentService).getProject(route.paramMap.get('id') ?? '').pipe(map(item => item ? 'index, follow' : 'noindex, follow'));
const articleTitle: ResolveFn<string> = route => inject(PortfolioContentService).getArticle(route.paramMap.get('id') ?? '').pipe(map(item => `${item?.title ?? 'Article not found'} | Souvik Dutta`));

export const routes: Routes = [
  ...adminEntry,
  {
    path: '',
    loadComponent: () => import('./layouts/public-layout/public-layout').then(m => m.PublicLayout),
    children: [
      { path: '', pathMatch: 'full', title: 'Home | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Java Full Stack Developer portfolio and featured projects.' },
        loadComponent: () => import('./features/home/home').then(m => m.Home) },
      { path: 'about', title: 'About Me | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Professional background and engineering approach.' },
        loadComponent: () => import('./features/about/about').then(m => m.About) },
      { path: 'skills', title: 'Technical Skills | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Java, Spring Boot, Angular, SQL and engineering skills.' },
        loadComponent: () => import('./features/skills/skills').then(m => m.Skills) },
      { path: 'experience', title: 'Professional Experience | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Professional Java development roles and contributions.' },
        loadComponent: () => import('./features/experience/experience').then(m => m.Experience) },
      { path: 'projects', title: 'Projects | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Enterprise GST, product authentication and insurance applications.' },
        loadComponent: () => import('./features/projects/projects').then(m => m.Projects) },
      { path: 'projects/:id', title: projectTitle,
        data: { description: 'Enterprise project details and professional contributions.' },
        resolve: { robots: projectRobots },
        loadComponent: () => import('./features/project-details/project-details').then(m => m.ProjectDetails) },
      { path: 'education', title: 'Education | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Academic background in computer science.' },
        loadComponent: () => import('./features/education/education').then(m => m.Education) },
      { path: 'certifications', title: 'Certifications | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Professional development and completed courses.' },
        loadComponent: () => import('./features/certifications/certifications').then(m => m.Certifications) },
      { path: 'achievements', title: 'Achievements | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Application performance and process efficiency.' },
        loadComponent: () => import('./features/achievements/achievements').then(m => m.Achievements) },
      { path: 'github', title: 'GitHub | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Public development profile and portfolio repository.' },
        loadComponent: () => import('./features/github/github').then(m => m.Github) },
      { path: 'blog', title: 'Technical Blog | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Sample technical articles and learning notes.', robots: 'noindex, follow' },
        loadComponent: () => import('./features/blog/blog').then(m => m.Blog) },
      { path: 'blog/:id', title: articleTitle,
        data: { description: 'Sample technical article for editorial review.', robots: 'noindex, follow' },
        loadComponent: () => import('./features/blog-details/blog-details').then(m => m.BlogDetails) },
      { path: 'resume', title: 'Resume | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Professional resume and technical experience.' },
        loadComponent: () => import('./features/resume/resume').then(m => m.Resume) },
      { path: 'contact', title: 'Contact | Souvik Dutta - Java Full Stack Developer',
        data: { description: 'Professional contact information and email draft form.' },
        loadComponent: () => import('./features/contact/contact').then(m => m.Contact) },
      ...(isDevMode() ? [{ path: 'ui-showcase', title: 'UI Component Showcase | Developer Portfolio',
        data: { description: 'Development component preview.', robots: 'noindex, nofollow' },
        loadComponent: () => import('./features/ui-showcase/ui-showcase').then(m => m.UiShowcase) }] : []),
      { path: '**', title: 'Page not found | Souvik Dutta', data: { description: 'The requested page is unavailable.', robots: 'noindex, follow' },
        loadComponent: () => import('./features/not-found/not-found').then(m => m.NotFound) }
    ]
  }
];
