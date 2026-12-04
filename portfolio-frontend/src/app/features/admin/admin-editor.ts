import { ChangeDetectionStrategy, Component, HostListener, inject, signal, viewChild } from '@angular/core';
import { DatePipe } from '@angular/common';
import { AbstractControl, FormControl, FormRecord, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AdminConfirm, AdminStatus, AdminUpload } from './admin-controls';
import { AdminMarkdown } from './admin-markdown';
import { contentModules, Field, Module, schemas, settingsGroups } from './admin-schema';
import { RecordItem, Status, Values } from './admin-seed';
import { AdminStore, downloadFile } from './admin-store';

function httpUrl(control: AbstractControl): ValidationErrors | null {
  if (!control.value) return null;
  try {
    return ['http:', 'https:'].includes(new URL(control.value).protocol) ? null : { url: true };
  } catch {
    return { url: true };
  }
}

function slugify(value: string): string {
  return value.toLowerCase().normalize('NFKD').replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
}

@Component({
  selector: 'app-admin-editor',
  imports: [AdminConfirm, AdminMarkdown, AdminStatus, AdminUpload, DatePipe, ReactiveFormsModule, RouterLink],
  templateUrl: './admin-editor.html',
  styles: [`@use './admin-ui' as ui; @include ui.controls;
    .editor { max-width: 58rem; } textarea { resize: vertical; }
    button[aria-pressed='true'] { border-color: var(--color-accent); color: var(--color-accent); }
    .record-preview { overflow-wrap: anywhere; } .file-preview { margin-block-start: .5rem; }`],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AdminEditor {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  protected readonly store = inject(AdminStore);
  private readonly confirm = viewChild.required(AdminConfirm);
  protected readonly module = this.route.snapshot.data['module'] as Module;
  protected readonly heading = contentModules[this.module];
  protected readonly singleton = this.module === 'profile' || this.module === 'settings';
  private readonly id = this.route.snapshot.paramMap.get('id');
  protected readonly form = new FormRecord<FormControl<string | boolean>>({});
  protected readonly error = signal('');
  protected readonly feedback = signal('');
  protected readonly preview = signal<Values | null>(null);
  protected readonly current = signal(this.findRecord());
  protected readonly missing = !!this.id && !this.current();
  protected readonly settings = Object.keys(settingsGroups) as (keyof typeof settingsGroups)[];
  protected readonly tab = signal<keyof typeof settingsGroups>('General');
  protected readonly fields = schemas[this.module];
  private original: Values = {};
  private stableId = this.current()?.id ?? crypto.randomUUID();

  constructor() {
    if (this.module === 'messages' && this.current()?.status === 'new') {
      this.store.changeStatus('messages', [this.stableId], 'read');
      this.current.set(this.findRecord());
    }
    const record = this.current();
    const title: Field = this.module === 'profile' ? this.fields[0] : {
      key: 'title', label: { settings: 'Website name', experience: 'Designation', education: 'Degree', resume: 'Document title' }[this.module as 'settings' | 'experience' | 'education' | 'resume'] ?? 'Title', required: true
    };
    this.addControl(title, record?.title);
    for (const field of this.fields) {
      if (field.key !== 'title') this.addControl(field, record?.values[field.key]);
      if (field.type === 'file' && this.module !== 'media') {
        const key = this.mediaKey(field.key);
        this.addControl({ key, label: field.label }, record?.values[key]);
      }
    }
    this.original = this.form.getRawValue();
  }

  private findRecord(): RecordItem | undefined {
    const list = this.store.records()[this.module];
    return this.singleton ? list[0] : list.find(item => item.id === this.id);
  }

  private addControl(field: Field, value?: string | boolean): void {
    const validators = [Validators.maxLength(field.type === 'textarea' ? 30000 : 300)];
    if (field.required && field.type !== 'file') validators.push(Validators.required);
    if (field.type === 'email') validators.push(Validators.email);
    if (field.type === 'url') validators.push(httpUrl);
    this.form.addControl(field.key, new FormControl(value ?? (field.type === 'checkbox' ? false : ''), {
      nonNullable: true, validators: field.type === 'file' ? [] : validators
    }));
  }

  protected visibleFields(): readonly Field[] {
    return this.module === 'settings' ? settingsGroups[this.tab()] : this.fields.filter(field => field.key !== 'title');
  }

  protected titleLabel(): string {
    return this.module === 'profile' ? 'Full name' : this.module === 'settings' ? 'Website name'
      : this.module === 'experience' ? 'Designation' : this.module === 'education' ? 'Degree' : 'Title';
  }

  protected fileKind(field: Field): 'pdf' | 'image' | 'all' {
    if (field.key === 'document') return 'pdf';
    return field.key === 'attachment' ? 'all' : 'image';
  }

  protected setFile(field: string, file: { name: string; url: string }): void {
    this.form.controls[field].setValue(file.url);
    this.form.controls[this.mediaKey(field)]?.setValue('');
    if (!this.form.controls['title'].value && (this.module === 'media' || this.module === 'resume')) {
      this.form.controls['title'].setValue(file.name);
    }
  }

  protected fileValue(key: string): string {
    const mediaId = this.form.controls[this.mediaKey(key)]?.value;
    const linked = this.store.records().media.find(item => item.id === mediaId);
    const value = String(linked?.values['attachment'] || this.form.controls[key]?.value || '');
    return /^data:(?:image\/(?:png|jpeg|webp|gif)|application\/pdf);base64,/.test(value) ? value : '';
  }

  protected mediaKey(key: string): string { return key + 'MediaId'; }

  protected libraryFiles(field: Field): RecordItem[] {
    const kind = this.fileKind(field);
    return this.store.records().media.filter(item => {
      const url = String(item.values['attachment'] || '');
      return url && (kind === 'all' || url.startsWith(kind === 'pdf' ? 'data:application/pdf' : 'data:image/'));
    });
  }

  protected clearFile(key: string): void {
    this.form.controls[key].setValue('');
    this.form.controls[this.mediaKey(key)]?.setValue('');
  }

  protected async copyFile(key: string): Promise<void> {
    try {
      await navigator.clipboard.writeText(this.fileValue(key));
      this.feedback.set('Media URL copied.');
    } catch {
      this.error.set('The clipboard is unavailable.');
    }
  }

  protected save(status = this.current()?.status ?? 'draft'): void {
    this.error.set('');
    this.form.markAllAsTouched();
    const raw = this.form.getRawValue();
    const values = Object.fromEntries(Object.entries(raw).map(([key, value]) => [key, typeof value === 'boolean' ? value : String(value ?? '').trim()]));
    const title = String(values['title'] ?? '');
    if (this.form.invalid || !title || this.fields.some(field => field.required && !(field.type === 'file' ? this.fileValue(field.key) : values[field.key]))) {
      this.error.set('Check required fields, lengths, email addresses and web URLs.');
      return;
    }
    if ((values['start'] && values['end'] && values['start'] > values['end'] && !values['current']) ||
        (values['startYear'] && values['endYear'] && Number(values['startYear']) > Number(values['endYear'])) ||
        (values['issued'] && values['expires'] && values['issued'] > values['expires'])) {
      this.error.set('The end date must be on or after the start date.');
      return;
    }
    const items = this.store.records()[this.module];
    if (items.some(row => row.id !== this.stableId && row.title.toLowerCase() === title.toLowerCase() &&
        (this.module !== 'resume' || row.values['version'] === values['version']))) {
      this.error.set('A matching record already exists.');
      return;
    }
    if (this.module === 'blog' || this.module === 'projects') {
      values['slug'] = slugify(String(values['slug'] || title));
      if (!values['slug'] || items.some(row => row.id !== this.stableId && row.values['slug'] === values['slug'])) {
        this.error.set('Enter a unique URL slug.');
        return;
      }
    }
    if (this.module === 'experience' && values['current']) values['end'] = '';
    const item: RecordItem = { ...this.current(), id: this.stableId, title, status, values, updated: '' };
    if (this.module === 'resume' && status === 'published') {
      const old = items.filter(row => row.id !== item.id && row.status === 'published');
      if (old.length) this.store.changeStatus('resume', old.map(row => row.id), 'draft');
    }
    const before = this.current()?.status;
    this.store.save(this.module, item);
    if (before !== status && status === 'published') this.store.logAction('Publish', this.module, title);
    this.current.set(this.store.records()[this.module].find(row => row.id === item.id));
    this.form.reset(values);
    this.original = this.form.getRawValue();
    this.feedback.set(status === 'published' ? 'Published in the demo.' : 'Saved.');
    if (!this.singleton && !this.id) void this.router.navigate(['/admin', this.module, this.stableId, 'edit'], { replaceUrl: true });
  }

  protected reset(): void {
    this.form.reset(this.original);
    this.preview.set(null);
    this.error.set('');
  }

  protected readingTime(text: string): number {
    return Math.max(1, Math.ceil(text.trim().split(/\s+/).filter(Boolean).length / 220));
  }

  protected experienceDuration(values: Values): string {
    if (!values['start']) return String(values['period'] || '');
    const start = new Date(String(values['start']));
    const end = values['current'] ? new Date() : new Date(String(values['end']));
    if (!Number.isFinite(end.getTime()) || end < start) return '';
    const months = (end.getUTCFullYear() - start.getUTCFullYear()) * 12 + end.getUTCMonth() - start.getUTCMonth();
    return Math.floor(months / 12) + ' years, ' + months % 12 + ' months';
  }

  protected updateMessage(status: Status): void {
    this.store.changeStatus('messages', [this.stableId], status);
    this.current.set(this.findRecord());
    this.feedback.set('Status updated.');
  }

  protected removeMessage(): void {
    this.confirm().open('Delete this message?', () => {
      this.store.remove('messages', [this.stableId]);
      void this.router.navigateByUrl('/admin/messages');
    });
  }

  protected backup(): void {
    downloadFile('portfolio-demo-backup.json', JSON.stringify(this.store.records(), null, 2), 'application/json');
  }

  protected string(value: unknown): string { return String(value ?? ''); }

  canLeave(): boolean {
    return this.module === 'messages' ||
      JSON.stringify(this.original) === JSON.stringify(this.form.getRawValue()) ||
      window.confirm('Discard your unsaved changes?');
  }

  @HostListener('window:beforeunload', ['$event'])
  beforeUnload(event: BeforeUnloadEvent): void {
    if (this.module !== 'messages' && JSON.stringify(this.original) !== JSON.stringify(this.form.getRawValue())) {
      event.preventDefault();
      event.returnValue = '';
    }
  }
}
