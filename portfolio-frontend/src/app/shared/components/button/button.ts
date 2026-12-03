import { Component, ChangeDetectionStrategy, input, output } from '@angular/core';
import type { ButtonVariant, UiSize } from '../../models/ui.model';
@Component({ selector: 'app-button', standalone: true, imports: [], templateUrl: './button.html', styleUrl: './button.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class Button {
  readonly variant = input<ButtonVariant>('primary');
  readonly size = input<UiSize>('md');
  readonly disabled = input(false);
  readonly loading = input(false);
  readonly type = input<'button' | 'submit' | 'reset'>('button');
  readonly pressed = output<void>();
}
