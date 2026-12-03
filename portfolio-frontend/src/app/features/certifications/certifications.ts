import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { ContentCard } from '../../shared/components/content-card/content-card';

@Component({
  selector: 'app-certifications', standalone: true,
  imports: [PageHeader, ContentCard],
  templateUrl: './certifications.html', styleUrl: './certifications.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Certifications {
  private readonly content = inject(PortfolioContentService);
  protected readonly certifications = toSignal(this.content.getCertifications(), { initialValue: [] });
}
