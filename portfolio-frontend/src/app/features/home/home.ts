
import {
  ChangeDetectionStrategy,
  Component,
  inject
} from '@angular/core';

import { toSignal } from '@angular/core/rxjs-interop';

import {
  LucideCoffee,
  LucideServer,
  LucideCodeXml
} from '@lucide/angular';

import { PortfolioService } from '../../core/services/portfolio';

@Component({

  selector: 'app-home',

  standalone: true,

  imports: [
    LucideCoffee,
    LucideServer,
    LucideCodeXml
  ],

  templateUrl: './home.html',

  styleUrl: './home.scss',

  changeDetection: ChangeDetectionStrategy.OnPush

})
export class Home {

  // ========================================
  // 1. Dependency Injection
  // ========================================

  private readonly portfolioService =
    inject(PortfolioService);


  // ========================================
  // 2. Reactive Portfolio Profile
  // ========================================

  protected readonly profile = toSignal(

    this.portfolioService.getProfile(),

    {
      initialValue: null
    }

  );

}
