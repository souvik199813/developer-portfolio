
import {
  ChangeDetectionStrategy,
  Component
} from '@angular/core';

import { RouterOutlet } from '@angular/router';

import { Navbar }
  from '../../shared/components/navbar/navbar';

import { Footer }
  from '../../shared/components/footer/footer';

@Component({
  selector: 'app-public-layout',

  standalone: true,

  imports: [
    RouterOutlet,
    Navbar,
    Footer
  ],

  templateUrl: './public-layout.html',

  styleUrl: './public-layout.scss',

  changeDetection: ChangeDetectionStrategy.OnPush
})
export class PublicLayout {

}
