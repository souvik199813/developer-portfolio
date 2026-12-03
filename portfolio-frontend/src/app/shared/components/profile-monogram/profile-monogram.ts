import { ChangeDetectionStrategy, Component, input } from '@angular/core';

@Component({
  selector: 'app-profile-monogram',
  template: '<span aria-hidden="true">{{ initials() }}</span>',
  styles: [`
    :host {
      display: grid;
      place-items: center;
      inline-size: var(--monogram-size, 6rem);
      aspect-ratio: 1;
      border: 1px solid var(--border-color);
      border-radius: 28%;
      background: linear-gradient(145deg, var(--bg-secondary), var(--bg-tertiary));
      color: var(--color-accent);
      font: 700 var(--monogram-font-size, 2.5rem) / 1 'Space Grotesk', sans-serif;
      box-shadow: var(--shadow-md);
    }
  `],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class ProfileMonogram {
  readonly initials = input.required<string>();
}
