import { Component, ChangeDetectionStrategy, input } from '@angular/core';
@Component({ selector: 'app-card', standalone: true, imports: [], templateUrl: './card.html', styleUrl: './card.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class Card {
  readonly elevated = input(false);
}
