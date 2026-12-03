import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { ContentCard } from '../../shared/components/content-card/content-card';

@Component({
  selector: 'app-achievements', standalone: true,
  imports: [PageHeader, ContentCard],
  templateUrl: './achievements.html', styleUrl: './achievements.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Achievements {
  private readonly content = inject(PortfolioContentService);
  protected readonly achievements = toSignal(this.content.getAchievements(), { initialValue: [] });
}
