import { Component, ChangeDetectionStrategy, input } from '@angular/core';
import type { BadgeTone } from '../../models/ui.model';
@Component({ selector: 'app-badge', standalone: true, imports: [], templateUrl: './badge.html', styleUrl: './badge.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class Badge {
  readonly label = input('');
  readonly tone = input<BadgeTone>('neutral');
}
