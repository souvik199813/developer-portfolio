import { Component, ChangeDetectionStrategy, input } from '@angular/core';
@Component({ selector: 'app-stat-card', standalone: true, imports: [], templateUrl: './stat-card.html', styleUrl: './stat-card.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class StatCard {
  readonly value = input<string | number>('');
  readonly label = input('');
}
