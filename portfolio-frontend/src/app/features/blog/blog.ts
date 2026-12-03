import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { ContentCard } from '../../shared/components/content-card/content-card';
import { RouterLink } from '@angular/router';
import { EmptyState } from '../../shared/components/empty-state/empty-state';
import { Button } from '../../shared/components/button/button';
import { computed, signal } from '@angular/core';
@Component({
  selector: 'app-blog', standalone: true,
  imports: [PageHeader, ContentCard, RouterLink, EmptyState, Button],
  templateUrl: './blog.html', styleUrl: './blog.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Blog {
  private readonly content = inject(PortfolioContentService);
  protected readonly articles = toSignal(this.content.getArticles(), { initialValue: [] });
  protected readonly query = signal('');
  protected readonly filtered = computed(() => {
    const term = this.query().trim().toLowerCase();
    return this.articles().filter(article => [article.title, article.category, article.summary].some(value => value.toLowerCase().includes(term)));
  });
}
