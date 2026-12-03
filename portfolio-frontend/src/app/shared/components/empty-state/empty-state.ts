import { Component, ChangeDetectionStrategy, input, output } from '@angular/core';
import { Button } from '../button/button';
@Component({ selector: 'app-empty-state', standalone: true, imports: [Button], templateUrl: './empty-state.html', styleUrl: './empty-state.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class EmptyState {
  readonly title = input('No results');
  readonly message = input('');
  readonly actionLabel = input('');
  readonly action = output<void>();
}
