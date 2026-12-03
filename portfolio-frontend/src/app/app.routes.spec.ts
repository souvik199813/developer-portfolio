import { TestBed } from '@angular/core/testing';
import { Meta, Title } from '@angular/platform-browser';
import { provideRouter, Router } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from './app.routes';
import { PublicLayout } from './layouts/public-layout/public-layout';
import { PortfolioSeoService } from './core/services/portfolio-seo';
import { PORTFOLIO_PROFILE } from './core/constants/portfolio.constants';

describe('Public portfolio routing', () => {
  let harness: RouterTestingHarness;
  let router: Router;
  let title: Title;
  let meta: Meta;
  beforeEach(async () => {
    TestBed.configureTestingModule({ providers: [provideRouter(routes)] });
    router = TestBed.inject(Router); title = TestBed.inject(Title); meta = TestBed.inject(Meta);
    TestBed.inject(PortfolioSeoService);
    harness = await RouterTestingHarness.create();
  });
  afterEach(() => { meta.removeTag('name="description"'); meta.removeTag('name="robots"'); });
  async function navigate(url: string): Promise<HTMLElement> {
    await harness.navigateByUrl(url);
    harness.detectChanges();
    if (!harness.routeNativeElement) throw new Error('Missing public route element');
    return harness.routeNativeElement;
  }
  const cases = [
    ['/', 'app-home', PORTFOLIO_PROFILE.fullName],
    ['/about', 'app-about', 'About Me'],
    ['/skills', 'app-skills', 'Technical Skills'],
    ['/experience', 'app-experience', 'Professional Experience'],
    ['/projects', 'app-projects', 'Projects'],
    ['/projects/bescom-gst', 'app-project-details', 'BESCOM Application'],
    ['/education', 'app-education', 'Education'],
    ['/certifications', 'app-certifications', 'Certifications'],
    ['/achievements', 'app-achievements', 'Achievements'],
    ['/github', 'app-github', 'GitHub'],
    ['/blog', 'app-blog', 'Technical Blog'],
    ['/blog/angular-reusable-components', 'app-blog-details', 'Building reusable Angular components'],
    ['/resume', 'app-resume', 'Resume'],
    ['/contact', 'app-contact', 'Contact'],
    ['/unknown-portfolio-page', 'app-not-found', 'Page not found']
  ] as const;
  for (const [url, selector, heading] of cases) {
    it(`renders ${url} inside the public layout`, async () => {
      const element = await navigate(url);
      expect(router.url).toBe(url);
      expect(element.querySelector(`main#main-content ${selector}`)).not.toBeNull();
      expect(element.querySelector('h1')?.textContent).toContain(heading);
      expect(element.querySelectorAll('h1').length).toBe(1);
      expect(element.querySelectorAll('app-navbar').length).toBe(1);
      expect(element.querySelectorAll('app-footer').length).toBe(1);
    });
  }
  it('loads PublicLayout for the Home route', async () => expect(await harness.navigateByUrl('/', PublicLayout)).toBeInstanceOf(PublicLayout));
  it('sets the Home browser title', async () => { await navigate('/'); expect(title.getTitle()).toBe('Home | Souvik Dutta - Java Full Stack Developer'); });
  it('sets a project-specific title', async () => { await navigate('/projects/silk-mark'); expect(title.getTitle()).toContain('Silk Mark Organization of India'); });
  it('updates project content when the route parameter changes', async () => { await navigate('/projects/bescom-gst'); const element = await navigate('/projects/claim-management'); expect(element.querySelector('h1')?.textContent).toContain('Claim Management System'); });
  it('handles an unknown project', async () => { const element = await navigate('/projects/unknown'); expect(element.querySelector('h1')?.textContent).toContain('Project not found'); expect(meta.getTag('name="robots"')?.content).toContain('noindex'); });
  it('updates article content when the route parameter changes', async () => { await navigate('/blog/angular-reusable-components'); const element = await navigate('/blog/sql-performance-basics'); expect(element.querySelector('h1')?.textContent).toContain('Investigating slow SQL queries'); });
  it('handles an unknown article', async () => { const element = await navigate('/blog/unknown'); expect(element.querySelector('h1')?.textContent).toContain('Article not found'); });
  it('updates meta description on navigation', async () => { await navigate('/about'); const previous = meta.getTag('name="description"')?.content; await navigate('/skills'); expect(meta.getTag('name="description"')?.content).not.toBe(previous); });
  it('sets noindex for the custom 404', async () => { await navigate('/unknown'); expect(meta.getTag('name="robots"')?.content).toContain('noindex'); });
  it('restores index metadata for regular pages', async () => { await navigate('/unknown'); await navigate('/'); expect(meta.getTag('name="robots"')?.content).toBe('index, follow'); });
  it('loads development component showcase', async () => { const element = await navigate('/ui-showcase'); expect(element.querySelector('app-ui-showcase')).not.toBeNull(); });
});
