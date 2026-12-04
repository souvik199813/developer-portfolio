import { ChangeDetectionStrategy, Component, computed, inject, signal, viewChild } from '@angular/core';
import { DatePipe } from '@angular/common';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { debounceTime, Subject } from 'rxjs';
import { AdminConfirm, AdminPagination, AdminStatus } from './admin-controls';
import { contentModules, Module } from './admin-schema';
import { RecordItem, Status } from './admin-seed';
import { AdminStore, exportCsv } from './admin-store';

@Component({
  selector: 'app-admin-records',
  imports: [AdminConfirm, AdminPagination, AdminStatus, DatePipe, RouterLink],
  templateUrl: './admin-records.html',
  styles: [`@use './admin-ui' as ui; @include ui.controls;
    td.actions-cell { min-width: 14rem; } th:first-child { width: 3rem; } .filters { align-items: end; }`],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AdminRecords {
  protected readonly store = inject(AdminStore);
  private readonly confirm = viewChild.required(AdminConfirm);
  private readonly searches = new Subject<string>();
  private readonly search = toSignal(this.searches.pipe(debounceTime(180)), { initialValue: '' });
  protected readonly module = inject(ActivatedRoute).snapshot.data['module'] as Module;
  protected readonly heading = contentModules[this.module];
  protected readonly collection = computed(() => this.store.records()[this.module]);
  protected readonly statuses: readonly Status[] = this.module === 'messages'
    ? ['new', 'read', 'replied', 'archived', 'spam'] : ['published', 'draft', 'archived'];
  protected readonly category = signal('');
  protected readonly status = signal('');
  protected readonly sort = signal('order');
  protected readonly categories = computed(() => [...new Set(this.collection().map(row => String(row.values['category'] ?? '')).filter(Boolean))].sort());
  protected readonly selection = signal<string[]>([]);
  protected readonly feedback = signal('');
  protected readonly page = signal(1);
  private readonly size = 8;
  protected readonly rows = computed(() => {
    const term = this.search().trim().toLowerCase();
    return this.collection().filter(row =>
      (!this.status() || row.status === this.status()) &&
      (!this.category() || row.values['category'] === this.category()) &&
      [row.title, row.values['category'], row.values['sender'], row.values['email']].some(value => String(value ?? '').toLowerCase().includes(term))
    ).sort((a, b) => this.sort() === 'recent' ? b.updated.localeCompare(a.updated)
      : this.sort() === 'title-desc' ? b.title.localeCompare(a.title)
      : this.sort() === 'title' ? a.title.localeCompare(b.title)
      : Number(a.values['order'] || 0) - Number(b.values['order'] || 0));
  });
  protected readonly pageCount = computed(() => Math.max(1, Math.ceil(this.rows().length / this.size)));
  protected readonly currentPage = computed(() => Math.min(this.page(), this.pageCount()));
  protected readonly visible = computed(() => this.rows().slice((this.currentPage() - 1) * this.size, this.currentPage() * this.size));
  protected readonly published = computed(() => this.collection().filter(row => row.status === 'published').length);
  protected readonly drafts = computed(() => this.collection().filter(row => row.status === 'draft').length);

  protected searchFor(value: string): void { this.searches.next(value); this.page.set(1); }

  protected select(ids: readonly string[], checked: boolean): void {
    this.selection.update(previous => checked ? [...new Set([...previous, ...ids])] : previous.filter(id => !ids.includes(id)));
  }

  protected selectPage(checked: boolean): void {
    this.select(this.visible().map(row => row.id), checked);
  }

  protected readonly pageSelected = computed(() => this.visible().length > 0 && this.visible().every(row => this.selection().includes(row.id)));

  protected changeStatus(ids: readonly string[], status: Status): void {
    this.store.changeStatus(this.module, ids, status);
    this.selection.set([]);
    this.feedback.set('Status updated.');
  }

  protected remove(ids: readonly string[]): void {
    if (this.module === 'media' && ids.some(id => this.store.mediaUsage(id))) {
      this.feedback.set('Remove content references before deleting media in use.');
      return;
    }
    this.confirm().open('Delete ' + ids.length + (ids.length === 1 ? ' record?' : ' records?'), () => {
      this.store.remove(this.module, ids);
      this.select(ids, false);
      this.feedback.set('Deleted ' + ids.length + (ids.length === 1 ? ' record.' : ' records.'));
    });
  }

  protected duplicate(row: RecordItem): void {
    const id = crypto.randomUUID();
    const base = row.title + ' (copy)';
    let title = base;
    let suffix = 2;
    while (this.collection().some(item => item.title === title)) title = base + ' ' + suffix++;
    this.store.save(this.module, {
      ...row, id, title, status: 'draft', published: undefined,
      values: { ...row.values, slug: String(row.values['slug'] || 'copy') + '-' + id.slice(0, 8) }
    });
    this.feedback.set('Draft copy created.');
  }

  protected reset(): void {
    if (this.module === 'media' && this.collection().some(item => this.store.mediaUsage(item.id))) {
      this.feedback.set('Remove content references before resetting the media library.');
      return;
    }
    this.confirm().open('Reset this module to its original demo records?', () => {
      this.store.reset(this.module);
      this.selection.set([]);
      this.page.set(1);
      this.feedback.set('Demo records restored.');
    });
  }

  protected exportMessages(): void {
    exportCsv('messages-demo.csv', [['Sender', 'Email', 'Subject', 'Message', 'Status', 'Received'],
      ...this.rows().map(row => [String(row.values['sender']), String(row.values['email']), row.title,
        String(row.values['description']), row.status, this.receivedDate(row)])]);
  }

  protected toggleStar(row: RecordItem): void {
    this.store.save(this.module, { ...row, values: { ...row.values, starred: !row.values['starred'] } });
    this.feedback.set('Star updated.');
  }

  protected receivedDate(row: RecordItem): string {
    const received = row.values['received'];
    return this.module === 'messages' && typeof received === 'string' ? received : row.updated;
  }

  protected expiry(row: RecordItem): string {
    const expiry = row.values['expires'];
    if (!expiry) return 'No expiry';
    return String(expiry) < new Date().toISOString().slice(0, 10) ? 'Expired' : 'Active';
  }
}
