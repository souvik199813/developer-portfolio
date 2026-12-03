import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { Badge } from '../badge/badge';
import { Card } from '../card/card';

@Component({
  selector: 'app-content-card',
  imports: [Badge, Card],
  templateUrl: './content-card.html',
  styleUrl: './content-card.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ContentCard {
  readonly title = input.required<string>();
  readonly label = input<string>();
  readonly description = input<string>();
  readonly detail = input<string>();
}
