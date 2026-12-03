import { Component, ChangeDetectionStrategy, input } from '@angular/core';
import { Badge } from '../badge/badge';
import type { SkillItem } from '../../models/ui.model';
@Component({ selector: 'app-skill-card', standalone: true, imports: [Badge], templateUrl: './skill-card.html', styleUrl: './skill-card.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class SkillCard {
  readonly skill = input<SkillItem>({name:'',category:'',technologies:[]});
}
