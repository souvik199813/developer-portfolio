import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { Card } from '../../shared/components/card/card';
import { Badge } from '../../shared/components/badge/badge';
import { RouterLink } from '@angular/router';
import { ActivatedRoute } from '@angular/router';
import { switchMap } from 'rxjs';
@Component({
  selector: 'app-project-details', standalone: true,
  imports: [PageHeader, Card, Badge, RouterLink],
  templateUrl: './project-details.html', styleUrl: './project-details.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProjectDetails {
  private readonly route = inject(ActivatedRoute);
  private readonly content = inject(PortfolioContentService);
  protected readonly project = toSignal(this.route.paramMap.pipe(switchMap(params => this.content.getProject(params.get('id') ?? ''))), { initialValue: null });
}
