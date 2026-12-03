import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { Card } from '../../shared/components/card/card';
import { RouterLink } from '@angular/router';
import { ActivatedRoute } from '@angular/router';
import { switchMap } from 'rxjs';
@Component({
  selector: 'app-blog-details', standalone: true,
  imports: [PageHeader, Card, RouterLink],
  templateUrl: './blog-details.html', styleUrl: './blog-details.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class BlogDetails {
  private readonly route = inject(ActivatedRoute);
  private readonly content = inject(PortfolioContentService);
  protected readonly article = toSignal(this.route.paramMap.pipe(switchMap(params => this.content.getArticle(params.get('id') ?? ''))), { initialValue: null });
}
