import {
  ChangeDetectionStrategy,
  Component,
  inject
} from '@angular/core';

import {
  LucideSun,
  LucideMoon
} from '@lucide/angular';

import { ThemeService } from '../../../core/services/theme';

@Component({
  selector: 'app-theme-toggle',
  standalone: true,
  imports: [
    LucideSun,
    LucideMoon
  ],
  templateUrl: './theme-toggle.html',
  styleUrl: './theme-toggle.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ThemeToggle {

  protected readonly themeService = inject(ThemeService);

  protected toggleTheme(): void {
    this.themeService.toggleTheme();
  }
}
