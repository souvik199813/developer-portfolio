import { DOCUMENT } from '@angular/common';

import {
  Injectable,
  signal,
  computed,
  effect,
  inject
} from '@angular/core';

import { Theme } from '../models/theme.model';

@Injectable({
  providedIn: 'root'
})
export class ThemeService {

  // Inject browser document
  private readonly document = inject(DOCUMENT);

  // Local storage key
  private readonly storageKey = 'portfolio-theme';

  // Internal writable signal
  private readonly themeSignal =
    signal<Theme>(this.getInitialTheme());

  // Public read-only signal
  readonly theme = this.themeSignal.asReadonly();

  // Computed state
  readonly isDarkMode = computed(
    () => this.theme() === 'dark'
  );

  constructor() {

    effect(() => {

      const currentTheme = this.theme();

      // Apply theme to HTML element
      this.document.documentElement.setAttribute(
        'data-theme',
        currentTheme
      );

      // Persist theme preference
      try {
        localStorage.setItem(
          this.storageKey,
          currentTheme
        );
      } catch {
        // Theme switching still works if storage is unavailable
      }

    });

  }

  // Set a specific theme
  setTheme(theme: Theme): void {
    this.themeSignal.set(theme);
  }

  // Toggle between dark and light
  toggleTheme(): void {

    this.themeSignal.update(
      currentTheme =>
        currentTheme === 'dark' ? 'light' : 'dark'
    );

  }

  // Determine initial application theme
  private getInitialTheme(): Theme {

    try {

      const savedTheme =
        localStorage.getItem(this.storageKey);

      if (savedTheme === 'dark' || savedTheme === 'light') {
        return savedTheme;
      }

    } catch {
      // Continue with system preference
    }

    // Safely check operating system preference
    if (
      this.document.defaultView
        ?.matchMedia?.('(prefers-color-scheme: dark)')
        ?.matches
    ) {
      return 'dark';
    }

    // Default fallback theme
    return 'light';

  }

}