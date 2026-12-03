import { ChangeDetectionStrategy, Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { LucideMenu, LucideX, LucideChevronDown } from '@lucide/angular';
import { ThemeToggle } from '../theme-toggle/theme-toggle';
import { NAVIGATION_ITEMS, PRIMARY_NAVIGATION, SECONDARY_NAVIGATION, ACTION_NAVIGATION } from '../../../core/constants/navigation.constants';
import type { NavigationItem } from '../../../core/models/navigation.model';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, LucideMenu, LucideX, LucideChevronDown, ThemeToggle],
  templateUrl: './navbar.html',
  styleUrl: './navbar.scss',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    '(document:click)': 'onDocumentClick($event)',
    '(window:resize)': 'onViewportResize()'
  }
})
export class Navbar {
  private readonly elementRef = inject<ElementRef<HTMLElement>>(ElementRef);
  private readonly moreMenuButton = viewChild<ElementRef<HTMLButtonElement>>('moreMenuButton');
  private readonly mobileMenuButton = viewChild<ElementRef<HTMLButtonElement>>('mobileMenuButton');
  private readonly desktopBreakpoint = 1024;
  private isDesktop = this.readDesktopViewport();

  protected readonly navigationItems: readonly NavigationItem[] = NAVIGATION_ITEMS;
  protected readonly primaryNavigation: readonly NavigationItem[] = PRIMARY_NAVIGATION;
  protected readonly secondaryNavigation: readonly NavigationItem[] = SECONDARY_NAVIGATION;
  protected readonly actionNavigation: readonly NavigationItem[] = ACTION_NAVIGATION;
  protected readonly isMobileMenuOpen = signal(false);
  protected readonly isMoreMenuOpen = signal(false);

  protected toggleMobileMenu(): void {
    this.isMobileMenuOpen.update(open => !open);
    this.closeMoreMenu();
  }

  protected toggleMoreMenu(): void {
    this.isMoreMenuOpen.update(open => !open);
    this.closeMobileMenu();
  }

  protected closeMobileMenu(): void { this.isMobileMenuOpen.set(false); }
  protected closeMoreMenu(): void { this.isMoreMenuOpen.set(false); }
  protected closeAllMenus(): void {
    this.closeMobileMenu();
    this.closeMoreMenu();
  }

  protected onDocumentClick(event: Event): void {
    if (!this.isMobileMenuOpen() && !this.isMoreMenuOpen()) return;
    const target = event.target;
    if (target instanceof Node && !this.elementRef.nativeElement.contains(target)) {
      this.closeAllMenus();
    }
  }

  protected onEscapeKey(event: Event): void {
    if (this.isMoreMenuOpen()) {
      event.preventDefault();
      this.closeMoreMenu();
      this.moreMenuButton()?.nativeElement.focus();
    } else if (this.isMobileMenuOpen()) {
      event.preventDefault();
      this.closeMobileMenu();
      this.mobileMenuButton()?.nativeElement.focus();
    }
  }

  protected onViewportResize(): void {
    const desktop = this.readDesktopViewport();
    if (desktop === this.isDesktop) return;
    this.isDesktop = desktop;
    const host = this.elementRef.nativeElement;
    const focused = host.ownerDocument.activeElement;
    const disappearing = desktop
      ? '.mobile-navigation, .mobile-menu-button'
      : '.desktop-navigation, .contact-button';
    const restoreFocus = focused && host.contains(focused) && focused.closest(disappearing);
    this.closeAllMenus();
    if (restoreFocus) {
      host.querySelector<HTMLElement>('.navbar-brand')?.focus();
    }
  }

  private readDesktopViewport(): boolean {
    return (this.elementRef.nativeElement.ownerDocument.defaultView?.innerWidth ?? 1024) >= this.desktopBreakpoint;
  }
}
