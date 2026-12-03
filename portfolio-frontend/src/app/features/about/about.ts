import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { Card } from '../../shared/components/card/card';
import { Badge } from '../../shared/components/badge/badge';
import { SocialLinks } from '../../shared/components/social-links/social-links';
import { RouterLink } from '@angular/router';
import { PortfolioService } from '../../core/services/portfolio';
import { ProfileMonogram } from '../../shared/components/profile-monogram/profile-monogram';

@Component({
  selector: 'app-about', standalone: true,
  imports: [ProfileMonogram, PageHeader, Card, Badge, SocialLinks, RouterLink],
  templateUrl: './about.html', styleUrl: './about.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class About {
  private readonly profileService = inject(PortfolioService);
  private readonly content = inject(PortfolioContentService);
  protected readonly profile = toSignal(this.profileService.getProfile(), { initialValue: null });
  protected readonly summary = toSignal(this.content.getSummary(), { initialValue: '' });
  protected readonly languages = toSignal(this.content.getLanguages(), { initialValue: [] });
  protected readonly links = toSignal(this.profileService.getSocialLinks(), { initialValue: [] });
}
