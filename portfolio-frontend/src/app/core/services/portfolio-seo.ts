import { Injectable, inject } from '@angular/core';
import { Meta } from '@angular/platform-browser';
import { NavigationEnd, Router } from '@angular/router';
import { filter } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';

@Injectable({ providedIn: 'root' })
export class PortfolioSeoService {
  private readonly router = inject(Router);
  private readonly meta = inject(Meta);
  constructor() {
    this.router.events.pipe(filter(event => event instanceof NavigationEnd), takeUntilDestroyed()).subscribe(() => this.update());
    this.update();
  }
  private update(): void {
    let route = this.router.routerState.snapshot.root;
    while (route.firstChild) route = route.firstChild;
    this.meta.updateTag({ name: 'description', content: route.data['description'] ?? 'Java Full Stack Developer portfolio.' });
    this.meta.updateTag({ name: 'robots', content: route.data['robots'] ?? 'index, follow' });
  }
}
