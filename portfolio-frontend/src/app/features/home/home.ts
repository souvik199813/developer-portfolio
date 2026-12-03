import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { RouterLink } from '@angular/router';
import { SectionHeader } from '../../shared/components/section-header/section-header';
import { StatCard } from '../../shared/components/stat-card/stat-card';
import { SkillCard } from '../../shared/components/skill-card/skill-card';
import { ProjectCard } from '../../shared/components/project-card/project-card';
import { SocialLinks } from '../../shared/components/social-links/social-links';
import { Card } from '../../shared/components/card/card';
import { PortfolioService } from '../../core/services/portfolio';
import { ProfileMonogram } from '../../shared/components/profile-monogram/profile-monogram';

@Component({
  selector: 'app-home', standalone: true,
  imports: [ProfileMonogram, RouterLink, SectionHeader, StatCard, SkillCard, ProjectCard, SocialLinks, Card],
  templateUrl: './home.html', styleUrl: './home.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Home {
  private readonly profileService = inject(PortfolioService);
  private readonly content = inject(PortfolioContentService);
  protected readonly profile = toSignal(this.profileService.getProfile(), { initialValue: null });
  protected readonly socialLinks = toSignal(this.profileService.getSocialLinks(), { initialValue: [] });
  protected readonly summary = toSignal(this.content.getSummary(), { initialValue: '' });
  protected readonly skills = toSignal(this.content.getSkills(), { initialValue: [] });
  protected readonly featuredProjects = toSignal(this.content.getFeaturedProjects(), { initialValue: [] });
}
