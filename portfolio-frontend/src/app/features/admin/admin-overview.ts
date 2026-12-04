import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { StatCard } from '../../shared/components/stat-card/stat-card';
import { AdminStore, exportCsv } from './admin-store';

const sampleDays = [132, 145, 172, 188, 174, 224, 213];
const pages = [['Home', 1480], ['Projects', 860], ['Resume', 640], ['Skills', 420], ['Contact', 242]] as const;

@Component({
  selector: 'app-admin-overview',
  imports: [DatePipe, DecimalPipe, RouterLink, StatCard],
  templateUrl: './admin-overview.html',
  styles: [`@use './admin-ui' as ui; @include ui.controls;
    .bars { display: flex; align-items: end; gap: 0.5rem; min-height: 9rem; flex-wrap: wrap; }
    .bar { flex: 1 0 3rem; display: grid; align-items: end; text-align: center; }
    .bar span { background: var(--color-accent); display: block; border-radius: 0.4rem; }
    .bar small { color: var(--text-muted); }`],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AdminOverview {
  protected readonly store = inject(AdminStore);
  protected readonly view = inject(ActivatedRoute).snapshot.data['view'] as 'dashboard' | 'analytics' | 'activity' | 'forbidden' | 'missing';
  protected readonly range = signal('7');
  protected readonly logModule = signal('');
  protected readonly start = signal('');
  protected readonly end = signal('');
  protected readonly pages = pages;
  protected readonly daily = computed(() => {
    const length = this.range() === 'custom' ? this.customLength() : Number(this.range());
    return Array.from({ length }, (_, index) => sampleDays[index % sampleDays.length]);
  });
  protected readonly totals = computed(() => {
    const visitors = this.daily().reduce((sum, count) => sum + count, 0);
    const views = Math.round(visitors * 2.92);
    const contacts = Math.round(visitors / 104);
    return [
      ['Visitors', visitors], ['Unique visitors', Math.round(visitors * 0.8)], ['Page views', views],
      ['Resume downloads', Math.round(visitors / 15)], ['Contact inquiries', contacts],
      ['Contact conversion', visitors ? (100 * contacts / visitors).toFixed(1) + '%' : '0%']
    ] as const;
  });
  protected readonly dashboard = computed(() => {
    const data = this.store.records();
    return [
      ['Projects', data.projects.length], ['Published projects', data.projects.filter(row => row.status === 'published').length],
      ['Technologies', data.skills.length], ['Experience roles', data.experience.length], ['Qualifications', data.education.length],
      ['Certifications', data.certifications.length], ['Published posts', data.blog.filter(row => row.status === 'published').length],
      ['Draft posts', data.blog.filter(row => row.status === 'draft').length], ['Unread messages', data.messages.filter(row => row.status === 'new').length]
    ] as const;
  });
  protected readonly missing = computed(() => {
    const values = this.store.records().profile[0]?.values;
    return ['intro', 'summary', 'photo', 'location', 'email', 'github', 'linkedin', 'languages'].filter(key => !values?.[key]);
  });
  protected readonly logs = computed(() => this.store.activity().filter(entry =>
    (!this.logModule() || entry.module === this.logModule()) &&
    (!this.start() || entry.date.slice(0, 10) >= this.start()) &&
    (!this.end() || entry.date.slice(0, 10) <= this.end())
  ));
  protected readonly logModules = computed(() => [...new Set(this.store.activity().map(item => item.module))]);

  protected export(): void {
    if (this.view === 'analytics') {
      exportCsv('analytics-demo.csv', [['Day', 'Visitors'], ...this.daily().map((value, index) => [String(index + 1), String(value)])]);
    } else {
      exportCsv('activity-demo.csv', [['Action', 'Module', 'Record', 'Actor', 'Date', 'Status'],
        ...this.logs().map(row => [row.action, row.module, row.record, row.actor, row.date, row.status])]);
    }
  }

  private customLength(): number {
    if (!this.start() || !this.end()) return 0;
    const days = Math.floor((Date.parse(this.end()) - Date.parse(this.start())) / 86400000) + 1;
    return Math.max(0, Math.min(days, 90));
  }
}
