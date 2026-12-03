import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { Card } from '../../shared/components/card/card';
import { Button } from '../../shared/components/button/button';
import { SocialLinks } from '../../shared/components/social-links/social-links';
import { ReactiveFormsModule } from '@angular/forms';
import { signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { PortfolioService } from '../../core/services/portfolio';
@Component({
  selector: 'app-contact', standalone: true,
  imports: [PageHeader, Card, Button, SocialLinks, ReactiveFormsModule],
  templateUrl: './contact.html', styleUrl: './contact.scss',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Contact {
  private readonly profileService = inject(PortfolioService);
  protected readonly profile = toSignal(this.profileService.getProfile(), { initialValue: null });
  protected readonly links = toSignal(this.profileService.getSocialLinks(), { initialValue: [] });
  readonly form = inject(NonNullableFormBuilder).group({
    name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100), Validators.pattern(/\S/)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    subject: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(120), Validators.pattern(/\S/)]],
    message: ['', [Validators.required, Validators.minLength(10), Validators.maxLength(1500), Validators.pattern(/\S/)]]
  });
  readonly draftUrl = signal<string | null>(null);
  constructor() { this.form.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => this.draftUrl.set(null)); }
  prepareEmail(): void {
    this.form.markAllAsTouched();
    this.draftUrl.set(null);
    const profile = this.profile();
    if (this.form.invalid || !profile) return;
    const value = this.form.getRawValue();
    const subject = value.subject.trim().replace(/[\r\n]/g, ' ');
    const body = `Name: ${value.name.trim()}\nEmail: ${value.email.trim()}\n\n${value.message.trim()}`;
    this.draftUrl.set(`mailto:${profile.email}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`);
  }
  protected reset(): void { this.form.reset(); this.draftUrl.set(null); }
}
