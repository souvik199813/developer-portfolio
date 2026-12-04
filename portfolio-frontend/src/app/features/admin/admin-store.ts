import { Injectable, signal } from '@angular/core';
import { Module } from './admin-schema';
import { RecordItem, Status, seedRecords } from './admin-seed';

export interface Activity {
  id: string;
  action: string;
  module: string;
  record: string;
  date: string;
  actor: string;
  status: string;
}

@Injectable({ providedIn: 'root' })
export class AdminStore {
  private readonly state = signal(seedRecords());
  private readonly log = signal<Activity[]>([]);
  readonly activity = this.log.asReadonly();
  readonly records = this.state.asReadonly();

  save(module: Module, record: RecordItem): void {
    const previous = this.state()[module].find(row => row.id === record.id);
    const updated = { ...record, updated: new Date().toISOString() };
    if (updated.status === 'published') updated.published ??= updated.updated;
    this.state.update(collection => ({
      ...collection,
      [module]: previous ? collection[module].map(row => row.id === record.id ? updated : row) : [...collection[module], updated]
    }));
    this.logAction(previous ? 'Update' : 'Create', module, record.title);
  }

  changeStatus(module: Module, ids: readonly string[], status: Status): void {
    const updated = new Date().toISOString();
    const matching = this.state()[module].filter(row => ids.includes(row.id));
    this.state.update(collection => ({
      ...collection,
      [module]: collection[module].map(row => ids.includes(row.id) ? {
        ...row, status, updated, published: status === 'published' ? row.published ?? updated : row.published
      } : row)
    }));
    const action = { published: 'Publish', draft: 'Unpublish', archived: 'Archive' }[status as 'published' | 'draft' | 'archived'] ?? 'Mark ' + status;
    for (const record of matching) this.logAction(action, module, record.title);
  }

  mediaUsage(id: string): number {
    return Object.values(this.state()).flat().filter(record =>
      Object.entries(record.values).some(([key, value]) => key.endsWith('MediaId') && value === id)
    ).length;
  }

  remove(module: Module, ids: readonly string[]): void {
    const removed = this.state()[module].filter(row => ids.includes(row.id));
    this.state.update(collection => ({ ...collection, [module]: collection[module].filter(row => !ids.includes(row.id)) }));
    for (const row of removed) this.logAction('Delete', module, row.title);
  }

  reset(module: Module): void {
    this.state.update(collection => ({ ...collection, [module]: seedRecords()[module] }));
    this.logAction('Reset', module, 'Demo records');
  }

  logAction(action: string, module: string, record: string): void {
    this.log.update(entries => [{
      id: crypto.randomUUID(), action, module, record, actor: 'Demo admin',
      date: new Date().toISOString(), status: 'Success'
    }, ...entries]);
  }
}

export function downloadFile(name: string, data: string, type: string): void {
  const href = URL.createObjectURL(new Blob([data], { type }));
  const anchor = document.createElement('a');
  anchor.href = href;
  anchor.download = name;
  anchor.click();
  setTimeout(() => URL.revokeObjectURL(href), 1000);
}

export function exportCsv(name: string, rows: readonly (readonly string[])[]): void {
  const cell = (value: string) => '"' + (/^[\s]*[=+@-]/.test(value) ? "'" : '') + value.replaceAll('"', '""') + '"';
  downloadFile(name, rows.map(row => row.map(cell).join(',')).join('\r\n'), 'text/csv;charset=utf-8');
}
