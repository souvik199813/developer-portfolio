import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { ThemeToggle } from '../../shared/components/theme-toggle/theme-toggle';
import { AdminSession } from '../../features/admin/admin-session';
import { contentModules } from '../../features/admin/admin-schema';

@Component({
  selector: 'app-admin-layout',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, ThemeToggle],
  templateUrl: './admin-layout.html',
  styleUrl: './admin-layout.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AdminLayout {
  protected readonly session = inject(AdminSession);
  protected readonly groups = [
    { title: 'Overview', links: [['dashboard', 'Dashboard']] },
    { title: 'Content', links: Object.entries(contentModules).filter(([key]) => !['messages', 'settings'].includes(key)) },
    { title: 'Monitoring', links: [['messages', 'Messages'], ['analytics', 'Analytics'], ['activity-logs', 'Activity log']] },
    { title: 'System', links: [['settings', 'Settings'], ['change-password', 'Change password']] }
  ];
}
