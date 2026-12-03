import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { Timeline } from '../../shared/components/timeline/timeline';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-experience', standalone: true,
  imports: [PageHeader, Timeline, RouterLink],
  templateUrl: './experience.html', styleUrl: './experience.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Experience {
  private readonly content = inject(PortfolioContentService);
  protected readonly experience = toSignal(this.content.getExperience(), { initialValue: [] });
}
