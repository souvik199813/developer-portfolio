import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, NEVER } from 'rxjs';
import { Home } from './home';
import { PortfolioService } from '../../core/services/portfolio';
import { PORTFOLIO_PROFILE } from '../../core/constants/portfolio.constants';
import { PROJECTS } from '../../core/constants/portfolio-content.constants';

describe('Home', () => {
  let fixture: ComponentFixture<Home>;
  let element: HTMLElement;
  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [Home], providers: [provideRouter([])] }).compileComponents();
    fixture = TestBed.createComponent(Home); fixture.detectChanges(); await fixture.whenStable(); element = fixture.nativeElement;
  });
  it('creates', () => expect(fixture.componentInstance).toBeTruthy());
  it('renders one primary heading', () => expect(element.querySelectorAll('h1').length).toBe(1));
  it('shows the profile name', () => expect(element.querySelector('h1')?.textContent).toContain(PORTFOLIO_PROFILE.fullName));
  it('shows the professional title', () => expect(element.querySelector('.hero-title')?.textContent).toContain(PORTFOLIO_PROFILE.professionalTitle));
  it('shows the description', () => expect(element.querySelector('.hero-description')?.textContent).toContain(PORTFOLIO_PROFILE.description));
  it('shows the location', () => expect(element.textContent).toContain(PORTFOLIO_PROFILE.location));
  it('links to projects', () => expect(element.querySelector('a[href="/projects"]')).not.toBeNull());
  it('links to resume', () => expect(element.querySelector('a[href="/resume"]')).not.toBeNull());
  it('links to skills', () => expect(element.querySelector('a[href="/skills"]')).not.toBeNull());
  it('links to contact', () => expect(element.querySelector('a[href="/contact"]')).not.toBeNull());
  it('links to GitHub page', () => expect(element.querySelector('a[href="/github"]')).not.toBeNull());
  it('renders three stat cards', () => expect(element.querySelectorAll('app-stat-card').length).toBe(3));
  it('renders three skill groups', () => expect(element.querySelectorAll('app-skill-card').length).toBe(3));
  it('renders featured project cards', () => expect(element.querySelectorAll('app-project-card').length).toBe(PROJECTS.filter(project => project.featured).length));
  it('links each featured project to its details', () => { for (const project of PROJECTS.filter(item => item.featured)) expect(element.querySelector(`a[href="/projects/${project.id}"]`)).not.toBeNull(); });
  it('renders social links', () => expect(element.querySelector('app-social-links a')).not.toBeNull());
  it('marks the decorative hero art hidden from assistive technology', () => expect(element.querySelector('.hero-art')?.getAttribute('aria-hidden')).toBe('true'));
});

describe('Home profile service integration', () => {
  it('renders the profile supplied by the service', async () => {
    const profile = { ...PORTFOLIO_PROFILE, fullName: 'Test Developer', professionalTitle: 'Test role' };
    await TestBed.configureTestingModule({ imports: [Home], providers: [provideRouter([]), { provide: PortfolioService, useValue: { getProfile: () => of(profile), getSocialLinks: () => of([]) } }] }).compileComponents();
    const fixture = TestBed.createComponent(Home); fixture.detectChanges(); await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('h1')?.textContent).toContain('Test Developer');
  });
  it('handles profile data not yet emitted', async () => {
    await TestBed.configureTestingModule({ imports: [Home], providers: [provideRouter([]), { provide: PortfolioService, useValue: { getProfile: () => NEVER, getSocialLinks: () => of([]) } }] }).compileComponents();
    const fixture = TestBed.createComponent(Home); fixture.detectChanges(); await fixture.whenStable();
    expect(fixture.nativeElement.querySelector('.hero')).toBeNull();
  });
});
