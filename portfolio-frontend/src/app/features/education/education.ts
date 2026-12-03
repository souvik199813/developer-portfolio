import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { ContentCard } from '../../shared/components/content-card/content-card';

@Component({
  selector: 'app-education', standalone: true,
  imports: [PageHeader, ContentCard],
  templateUrl: './education.html', styleUrl: './education.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Education {
  private readonly content = inject(PortfolioContentService);
  protected readonly education = toSignal(this.content.getEducation(), { initialValue: [] });
}
