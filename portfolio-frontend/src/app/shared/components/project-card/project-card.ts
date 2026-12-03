import { Component, ChangeDetectionStrategy, input } from '@angular/core';
import { Badge } from '../badge/badge';
import { RouterLink } from '@angular/router';
import type { ProjectItem } from '../../models/ui.model';
@Component({ selector: 'app-project-card', standalone: true, imports: [Badge, RouterLink], templateUrl: './project-card.html', styleUrl: './project-card.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class ProjectCard {
  readonly project = input<ProjectItem>({id:'',title:'',description:'',technologies:[]});
  readonly detailsLink = input<string | null>(null);
}
