import { Component, ChangeDetectionStrategy, input, computed } from '@angular/core';
@Component({ selector: 'app-skeleton-loader', standalone: true, imports: [], templateUrl: './skeleton-loader.html', styleUrl: './skeleton-loader.scss', changeDetection: ChangeDetectionStrategy.OnPush })
export class SkeletonLoader {
  readonly rows = input(3);
  protected readonly lines = computed(() => Array.from({length: Math.max(1,Math.min(20,Math.floor(this.rows()) || 1))}));
}
