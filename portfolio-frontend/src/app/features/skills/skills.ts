import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { SkillCard } from '../../shared/components/skill-card/skill-card';
import { EmptyState } from '../../shared/components/empty-state/empty-state';
import { Button } from '../../shared/components/button/button';
import { computed, signal } from '@angular/core';
@Component({
  selector: 'app-skills', standalone: true,
  imports: [PageHeader, SkillCard, EmptyState, Button],
  templateUrl: './skills.html', styleUrl: './skills.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Skills {
  private readonly content = inject(PortfolioContentService);
  protected readonly skills = toSignal(this.content.getSkills(), { initialValue: [] });
  protected readonly query = signal('');
  protected readonly filteredSkills = computed(() => {
    const term = this.query().trim().toLowerCase();
    return this.skills().filter(skill => [skill.name, skill.category, ...skill.technologies].some(value => value.toLowerCase().includes(term)));
  });
}
