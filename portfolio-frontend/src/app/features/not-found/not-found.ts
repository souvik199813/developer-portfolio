import { ChangeDetectionStrategy, Component } from '@angular/core';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-not-found', standalone: true,
  imports: [PageHeader, RouterLink],
  templateUrl: './not-found.html', styleUrl: './not-found.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class NotFound {

}
