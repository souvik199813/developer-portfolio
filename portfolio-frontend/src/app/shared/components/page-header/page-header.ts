import { Component, ChangeDetectionStrategy, input } from '@angular/core';
@Component({ selector: 'app-page-header', standalone: true, imports: [], templateUrl: './page-header.html', styleUrl: './page-header.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class PageHeader {
  readonly title = input('');
  readonly subtitle = input('');
  readonly description = input('');
}
