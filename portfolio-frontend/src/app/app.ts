import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { PortfolioSeoService } from './core/services/portfolio-seo';

@Component({
  selector: 'app-root', standalone: true, imports: [RouterOutlet],
  templateUrl: './app.html', styleUrl: './app.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class App {
  constructor() { inject(PortfolioSeoService); }
}
