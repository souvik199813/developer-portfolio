import { Component, ChangeDetectionStrategy, input } from '@angular/core';
import type { TimelineItem } from '../../models/ui.model';
@Component({ selector: 'app-timeline', standalone: true, imports: [], templateUrl: './timeline.html', styleUrl: './timeline.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class Timeline {
  readonly items = input<readonly TimelineItem[]>([]);
}
