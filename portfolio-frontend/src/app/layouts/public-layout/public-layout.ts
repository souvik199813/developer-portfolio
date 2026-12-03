import { ChangeDetectionStrategy, Component, ElementRef, viewChild } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { Navbar } from '../../shared/components/navbar/navbar';
import { Footer } from '../../shared/components/footer/footer';
import { BackToTop } from '../../shared/components/back-to-top/back-to-top';

@Component({
  selector: 'app-public-layout', standalone: true,
  imports: [RouterOutlet, Navbar, Footer, BackToTop],
  templateUrl: './public-layout.html', styleUrls: ['./public-layout.scss', './public-layout.print.scss'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class PublicLayout {
  private readonly mainContent = viewChild<ElementRef<HTMLElement>>('mainContent');
  protected skipToMain(event: Event): void {
    event.preventDefault();
    const main = this.mainContent()?.nativeElement;
    main?.focus({ preventScroll: true });
    main?.scrollIntoView?.({ block: 'start', behavior: 'instant' });
  }
}
