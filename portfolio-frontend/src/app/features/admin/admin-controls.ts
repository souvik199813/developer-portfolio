import { ChangeDetectionStrategy, Component, ElementRef, input, output, signal, viewChild } from '@angular/core';

@Component({
  selector: 'app-admin-pagination',
  template: `<nav aria-label="Record pages">
    <button type="button" [disabled]="page() <= 1" (click)="change.emit(page() - 1)">Previous</button>
    <span>Page {{ page() }} of {{ count() }}</span>
    <button type="button" [disabled]="page() >= count()" (click)="change.emit(page() + 1)">Next</button>
  </nav>`,
  styles: [`@use './admin-ui' as ui; @include ui.controls;
    nav { display: flex; flex-wrap: wrap; align-items: center; gap: 0.6rem; }`],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AdminPagination {
  readonly page = input.required<number>();
  readonly count = input.required<number>();
  readonly change = output<number>();
}

@Component({
  selector: 'app-admin-status',
  template: '<span [class]="status()">{{ status() }}</span>',
  styles: [`span { display:inline-block; padding:.2rem .55rem; border-radius:.4rem; background:var(--bg-tertiary); text-transform:capitalize; font-size:.8rem; font-weight:600; }
    .published, .read, .replied { color:var(--color-success); }
    .new { color:var(--color-accent); }
    .spam { color:var(--color-error); }`],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AdminStatus {
  readonly status = input.required<string>();
}

@Component({
  selector: 'app-admin-confirm',
  template: `<dialog #dialog aria-label="Confirm action" (close)="pending = undefined">
    <p>{{ message() }}</p>
    <form method="dialog" class="actions">
      <button autofocus value="cancel">Cancel</button><button value="confirm" class="primary" (click)="pending?.()">Confirm</button>
    </form>
  </dialog>`,
  styles: [`@use './admin-ui' as ui; @include ui.controls;
    dialog { margin: auto; padding: 1.25rem; max-width: min(28rem, 90vw); background: var(--bg-secondary); color: var(--text-primary); border: 1px solid var(--border-color); border-radius: 1rem; }
    dialog::backdrop { background: #0009; } form { margin-top: 1rem; }`],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AdminConfirm {
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');
  protected readonly message = signal('');
  protected pending?: () => void;

  open(message: string, action: () => void): void {
    this.message.set(message);
    this.pending = action;
    this.dialog().nativeElement.showModal();
  }
}

const allowedImages = ['image/png', 'image/jpeg', 'image/webp', 'image/gif'];
@Component({
  selector: 'app-admin-upload',
  template: `<div class="drop" (dragover)="$event.preventDefault()" (drop)="drop($event)">
    <label>{{ label() }} <input type="file" [accept]="accepted()" (change)="select($event)" /></label>
    <p>Drop a file here or choose one above. Maximum 5 MB.</p>
    @if (error()) { <p role="alert" class="error">{{ error() }}</p> }
  </div>`,
  styles: [`@use './admin-ui' as ui; @include ui.controls;
    .drop { padding: 0.75rem; border: 1px dashed var(--border-color); border-radius: .7rem; } p { font-size: .85rem; }`],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AdminUpload {
  readonly label = input.required<string>();
  readonly kind = input<'image' | 'pdf' | 'all'>('all');
  readonly picked = output<{ name: string; url: string }>();
  protected readonly error = signal('');
  private request = 0;

  protected accepted(): string {
    return (this.kind() === 'image' ? allowedImages : this.kind() === 'pdf' ? ['application/pdf'] : [...allowedImages, 'application/pdf']).join(',');
  }

  protected select(event: Event): void {
    const input = event.target as HTMLInputElement;
    void this.read(input.files?.[0]);
    input.value = '';
  }

  protected drop(event: DragEvent): void {
    event.preventDefault();
    void this.read(event.dataTransfer?.files[0]);
  }

  private async read(file?: File): Promise<void> {
    if (!file) return;
    const request = ++this.request;
    this.error.set('');
    if (!this.accepted().split(',').includes(file.type) || !file.size || file.size > 5 * 1024 * 1024) {
      this.error.set('Choose a supported, nonempty file under 5 MB.');
      return;
    }
    try {
      const result = await new Promise<string>((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = () => resolve(String(reader.result));
        reader.onerror = reject;
        reader.readAsDataURL(file);
      });
      if (request === this.request) this.picked.emit({ name: file.name, url: result });
    } catch {
      if (request === this.request) this.error.set('The selected file could not be read.');
    }
  }
}
