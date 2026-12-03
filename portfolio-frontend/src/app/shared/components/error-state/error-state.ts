import { Component, ChangeDetectionStrategy, input, output } from '@angular/core';
import { Button } from '../button/button';
@Component({ selector: 'app-error-state', standalone: true, imports: [Button], templateUrl: './error-state.html', styleUrl: './error-state.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class ErrorState {
  readonly title = input('Something went wrong');
  readonly message = input('');
  readonly actionLabel = input('');
  readonly retry = output<void>();
}
