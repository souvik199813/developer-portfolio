import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { Card } from '../../shared/components/card/card';
import { PortfolioService } from '../../core/services/portfolio';
@Component({
  selector: 'app-github', standalone: true,
  imports: [PageHeader, Card],
  templateUrl: './github.html', styleUrl: './github.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Github {
  private readonly profileService = inject(PortfolioService);
  private readonly content = inject(PortfolioContentService);
  protected readonly profile = toSignal(this.profileService.getProfile(), { initialValue: null });
  protected readonly repositoryUrl = toSignal(this.content.getRepositoryUrl(), { initialValue: '' });
}
