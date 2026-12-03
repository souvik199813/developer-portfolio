import { Component, ChangeDetectionStrategy, input } from '@angular/core';
@Component({ selector: 'app-loading-spinner', standalone: true, imports: [], templateUrl: './loading-spinner.html', styleUrl: './loading-spinner.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class LoadingSpinner {
  readonly label = input('Loading…');
}
