import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PortfolioContentService } from '../../core/services/portfolio-content';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { Card } from '../../shared/components/card/card';
import { Timeline } from '../../shared/components/timeline/timeline';
import { Badge } from '../../shared/components/badge/badge';
import { Button } from '../../shared/components/button/button';
import { RouterLink } from '@angular/router';
import { PortfolioService } from '../../core/services/portfolio';
import { DOCUMENT } from '@angular/common';
@Component({
  selector: 'app-resume', standalone: true,
  imports: [PageHeader, Card, Timeline, Badge, Button, RouterLink],
  templateUrl: './resume.html', styleUrl: './resume.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Resume {
  private readonly profileService = inject(PortfolioService);
  private readonly content = inject(PortfolioContentService);
  protected readonly profile = toSignal(this.profileService.getProfile(), { initialValue: null });
  protected readonly summary = toSignal(this.content.getSummary(), { initialValue: '' });
  protected readonly experience = toSignal(this.content.getExperience(), { initialValue: [] });
  protected readonly education = toSignal(this.content.getEducation(), { initialValue: [] });
  protected readonly skills = toSignal(this.content.getSkills(), { initialValue: [] });
  protected readonly certifications = toSignal(this.content.getCertifications(), { initialValue: [] });
  protected printResume(): void { this.document.defaultView?.print(); }
  private readonly document = inject(DOCUMENT);
}
