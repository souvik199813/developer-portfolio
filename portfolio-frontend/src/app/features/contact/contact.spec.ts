import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Contact } from './contact';
import { PORTFOLIO_PROFILE } from '../../core/constants/portfolio.constants';

describe('Contact', () => {
  let fixture: ComponentFixture<Contact>;
  let component: Contact;
  const valid = { name: 'Test Visitor', email: 'visitor@example.com', subject: 'Java & Angular opportunity', message: 'I would like to discuss a development project.' };
  beforeEach(async () => { await TestBed.configureTestingModule({ imports: [Contact] }).compileComponents(); fixture = TestBed.createComponent(Contact); component = fixture.componentInstance; fixture.detectChanges(); await fixture.whenStable(); });
  it('creates', () => expect(component).toBeTruthy());
  it('starts invalid', () => expect(component.form.invalid).toBe(true));
  it('validates email', () => { component.form.setValue({ ...valid, email: 'invalid' }); expect(component.form.controls.email.invalid).toBe(true); });
  it('validates required fields', () => { component.form.setValue({ ...valid, name: '' }); expect(component.form.controls.name.invalid).toBe(true); });
  it('rejects whitespace-only messages', () => { component.form.setValue({ ...valid, message: '            ' }); expect(component.form.controls.message.invalid).toBe(true); });
  it('validates minimum message length', () => { component.form.setValue({ ...valid, message: 'short' }); expect(component.form.controls.message.invalid).toBe(true); });
  it('validates maximum message length', () => { component.form.setValue({ ...valid, message: 'a'.repeat(1501) }); expect(component.form.controls.message.invalid).toBe(true); });
  it('does not create a draft for invalid input', () => { component.prepareEmail(); expect(component.draftUrl()).toBeNull(); expect(component.form.controls.name.touched).toBe(true); });
  it('creates an encoded mailto draft for valid input', () => { component.form.setValue(valid); component.prepareEmail(); expect(component.draftUrl()).toContain(`mailto:${PORTFOLIO_PROFILE.email}?subject=`); expect(component.draftUrl()).toContain(encodeURIComponent(valid.subject)); expect(component.draftUrl()).toContain(encodeURIComponent(valid.message)); });
  it('clears a draft when the form changes', () => { component.form.setValue(valid); component.prepareEmail(); component.form.controls.subject.setValue('Updated subject'); expect(component.draftUrl()).toBeNull(); });
  it('renders the draft link without claiming the message was sent', async () => { component.form.setValue(valid); component.prepareEmail(); fixture.detectChanges(); await fixture.whenStable(); const element: HTMLElement = fixture.nativeElement; expect(element.querySelector('a.draft-link')?.getAttribute('href')).toBe(component.draftUrl()); expect(element.textContent).toContain('review it before sending'); });
});
