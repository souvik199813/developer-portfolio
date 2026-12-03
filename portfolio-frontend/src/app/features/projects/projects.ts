import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { ProjectCard } from '../../shared/components/project-card/project-card';
import { EmptyState } from '../../shared/components/empty-state/empty-state';
import { Button } from '../../shared/components/button/button';
import { computed, signal } from '@angular/core';
@Component({
  selector: 'app-projects', standalone: true,
  imports: [PageHeader, ProjectCard, EmptyState, Button],
  templateUrl: './projects.html', styleUrl: './projects.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Projects {
  private readonly content = inject(PortfolioContentService);
  protected readonly projects = toSignal(this.content.getProjects(), { initialValue: [] });
  readonly query = signal('');
  readonly category = signal('');
  protected readonly categories = computed(() => [...new Set(this.projects().map(project => project.category))]);
  readonly filteredProjects = computed(() => {
    const term = this.query().trim().toLowerCase();
    return this.projects().filter(project => (!this.category() || project.category === this.category()) && [project.title, project.description, project.category, ...project.technologies].some(value => value.toLowerCase().includes(term)));
  });
  resetFilters(): void { this.query.set(''); this.category.set(''); }
}
