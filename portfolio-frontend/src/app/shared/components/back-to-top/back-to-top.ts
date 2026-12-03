import { Component, ChangeDetectionStrategy, input, inject, signal, computed, HostListener } from '@angular/core';
import { DOCUMENT } from '@angular/common';
import { LucideArrowUp } from '@lucide/angular';
@Component({ selector: 'app-back-to-top', standalone: true, imports: [LucideArrowUp], templateUrl: './back-to-top.html', styleUrl: './back-to-top.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class BackToTop {
  private readonly document = inject(DOCUMENT);
  readonly threshold = input(400);
  protected readonly scrollY = signal(0);
  protected readonly visible = computed(() => this.scrollY() >= this.threshold());
  @HostListener('window:scroll') protected onScroll(): void { this.scrollY.set(this.document.defaultView?.scrollY ?? 0); }
  protected goTop(): void { const win=this.document.defaultView; if (!win) return; win.scrollTo({top:0,behavior:win.matchMedia?.('(prefers-reduced-motion: reduce)')?.matches?'instant':'smooth'}); }
}
