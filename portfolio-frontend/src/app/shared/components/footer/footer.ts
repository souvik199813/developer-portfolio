
import {
  ChangeDetectionStrategy,
  Component,
  inject
} from '@angular/core';

import { RouterLink } from '@angular/router';

import { toSignal } from '@angular/core/rxjs-interop';

import {
  LucideCode,
  LucideMail,
  LucideMapPin,
  LucideHeart,
  LucideArrowUpRight
} from '@lucide/angular';

import { PortfolioService } from '../../../core/services/portfolio';

import {
  NAVIGATION_ITEMS
} from '../../../core/constants/navigation.constants';

import type {
  NavigationItem
} from '../../../core/models/navigation.model';

@Component({
  selector: 'app-footer',

  standalone: true,

  imports: [
    RouterLink,
    LucideCode,
    LucideMail,
    LucideMapPin,
    LucideHeart,
    LucideArrowUpRight
  ],

  templateUrl: './footer.html',

  styleUrl: './footer.scss',

  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Footer {

  // Dependency Injection
  private readonly portfolioService =
    inject(PortfolioService);


  // Portfolio profile information
  protected readonly profile = toSignal(
    this.portfolioService.getProfile(),
    { initialValue: null }
  );


  // Social media links
  protected readonly socialLinks = toSignal(
    this.portfolioService.getSocialLinks(),
    { initialValue: [] }
  );


  // Technology stack
  protected readonly technologyStack = toSignal(
    this.portfolioService.getTechnologyStack(),
    { initialValue: [] }
  );


  // Dynamic copyright year
  protected readonly currentYear =
    new Date().getFullYear();


  // Footer navigation configuration
  private readonly quickLinkIds = [
    'home',
    'about',
    'skills',
    'experience',
    'projects',
    'resume'
  ];


  // Filter existing navigation items
  protected readonly quickLinks: readonly NavigationItem[] =
    NAVIGATION_ITEMS.filter(item =>
      this.quickLinkIds.includes(item.id)
    );


  // Contact page navigation
  protected readonly contactRoute = '/contact';

}
