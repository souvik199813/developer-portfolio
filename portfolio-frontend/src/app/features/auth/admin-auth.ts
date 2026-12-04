import { ChangeDetectionStrategy, Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AdminSession } from '../../core/services/admin-session';
import { AdminStore } from '../admin/admin-store';

@Component({
  selector: 'app-admin-auth',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './admin-auth.html',
  styles: [`@use '../admin/admin-ui' as ui; @include ui.controls;
    .auth { max-width: 32rem; margin: clamp(1rem, 7vw, 5rem) auto; }
    :host { display: block; padding: 1rem; }`],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AdminAuth {
  private readonly router = inject(Router);
  private readonly auth = inject(AdminSession);
  private readonly store = inject(AdminStore);
  protected readonly mode = inject(ActivatedRoute).snapshot.data['mode'] as 'login' | 'forgot' | 'reset' | 'change';
  protected readonly heading = { login: 'Admin login', forgot: 'Recover password', reset: 'Reset password', change: 'Change password' }[this.mode];
  protected readonly showPassword = signal(false);
  protected readonly busy = signal(false);
  protected readonly feedback = signal('');
  protected readonly error = signal('');
  protected readonly form = new FormGroup({
    email: new FormControl('', { nonNullable: true, validators: ['login', 'forgot'].includes(this.mode) ? [Validators.required, Validators.email] : [] }),
    password: new FormControl('', { nonNullable: true, validators: this.mode === 'forgot' ? [] : [Validators.required, Validators.minLength(8)] }),
    confirm: new FormControl('', { nonNullable: true }),
    remember: new FormControl(false, { nonNullable: true })
  });

  async submit(): Promise<void> {
    if (this.busy()) return;
    this.form.markAllAsTouched();
    this.error.set('');
    if (this.form.invalid) {
      this.error.set('Check the email format and enter at least eight characters for the password where required.');
      return;
    }
    const { password, confirm, remember } = this.form.getRawValue();
    if (['reset', 'change'].includes(this.mode) && password !== confirm) {
      this.error.set('The passwords must match.');
      return;
    }
    this.busy.set(true);
    try {
      if (this.mode === 'login') {
        this.auth.start(remember);
        await this.router.navigateByUrl('/admin/dashboard');
      } else {
        this.feedback.set(this.mode === 'forgot' ? 'Recovery request simulated. You can open the demo reset form below.' : 'Password update simulated.');
        this.store.logAction(this.mode === 'forgot' ? 'Recovery' : 'Password update', 'Authentication', 'Demo account');
        this.form.reset();
      }
    } finally {
      this.busy.set(false);
    }
  }
}
