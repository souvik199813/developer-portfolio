import { Component, ChangeDetectionStrategy, input } from '@angular/core';
@Component({ selector: 'app-section-header', standalone: true, imports: [], templateUrl: './section-header.html', styleUrl: './section-header.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class SectionHeader {
  readonly title = input('');
  readonly subtitle = input('');
  readonly description = input('');
}
