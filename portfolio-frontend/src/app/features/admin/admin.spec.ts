import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from '../../app.routes';
import { AdminSession } from '../../core/services/admin-session';
import { AdminStore } from './admin-store';
import { adminEntry as productionEntry } from './admin-entry.production';

describe('Development admin CMS', () => {
  let router: Router;
  let harness: RouterTestingHarness;
  let session: AdminSession;
  let store: AdminStore;

  beforeEach(async () => {
    localStorage.removeItem('portfolio-admin-demo-session');
    TestBed.configureTestingModule({ providers: [provideRouter(routes)] });
    router = TestBed.inject(Router);
    session = TestBed.inject(AdminSession);
    store = TestBed.inject(AdminStore);
    harness = await RouterTestingHarness.create();
  });

  afterEach(() => session.logout());

  it('redirects guests away from protected editor routes', async () => {
    await harness.navigateByUrl('/admin/projects/new');
    expect(router.url).toBe('/admin/login');
    expect(harness.routeNativeElement?.querySelector('h1')?.textContent).toContain('Admin login');
  });

  it('redirects an active session away from login and renders calculated counts', async () => {
    session.start(false);
    await harness.navigateByUrl('/admin/login');
    expect(router.url).toBe('/admin/dashboard');
    expect(harness.routeNativeElement?.textContent).toContain('Published projects');
    expect(store.records().projects.length).toBe(3);
  }, 30000);

  it('publishes a new project through its editor without altering public content', async () => {
    session.start(false);
    await harness.navigateByUrl('/admin/projects/new');
    const page = harness.routeNativeElement!;
    const enter = (name: string, value: string) => {
      const element = page.querySelector<HTMLInputElement>('#record-' + name)!;
      element.value = value;
      element.dispatchEvent(new Event('input', { bubbles: true }));
    };
    enter('title', 'Portfolio Test Example');
    enter('category', 'Demonstration');
    enter('description', 'An example from the admin editor.');
    const publish = Array.from(page.querySelectorAll('button')).find(button => button.textContent?.trim() === 'Publish');
    expect(publish).toBeDefined();
    publish?.click();
    await harness.fixture.whenStable();
    const saved = store.records().projects.find(project => project.title === 'Portfolio Test Example');
    expect(saved?.values['slug']).toBe('portfolio-test-example');
    expect(saved?.status).toBe('published');
    expect(store.activity().some(entry => entry.action === 'Publish' && entry.record === saved?.title)).toBe(true);
    await harness.navigateByUrl('/projects/portfolio-test-example');
    expect(harness.routeNativeElement?.textContent).toContain('Project not found');
  });

  it('marks a message as read and retains the received timestamp', async () => {
    session.start(false);
    const original = store.records().messages[0];
    await harness.navigateByUrl('/admin/messages/' + original.id);
    const message = store.records().messages[0];
    expect(message.status).toBe('read');
    expect(message.values['received']).toBe(original.values['received']);
  });

  it('has no admin routes in the production entry', () => {
    expect(productionEntry).toEqual([]);
  });
});
