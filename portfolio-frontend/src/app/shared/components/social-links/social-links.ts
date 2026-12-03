import { Component, ChangeDetectionStrategy, input, computed } from '@angular/core';
import type { SocialLink } from '../../../core/models/portfolio.model';
@Component({ selector: 'app-social-links', standalone: true, imports: [], templateUrl: './social-links.html', styleUrl: './social-links.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class SocialLinks {
  readonly links = input<readonly SocialLink[]>([]);
  protected readonly safeLinks = computed(() => this.links().filter(link => /^(https:\/\/|mailto:)/i.test(link.url)));
}
