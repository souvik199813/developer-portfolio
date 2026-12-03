
import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import { provideRouter } from '@angular/router';

import { of } from 'rxjs';

import { Footer } from './footer';

import { PortfolioService }
  from '../../../core/services/portfolio';

import {
  PORTFOLIO_PROFILE,
  SOCIAL_LINKS,
  PORTFOLIO_TECH_STACK
} from '../../../core/constants/portfolio.constants';

describe('Footer', () => {

  let component: Footer;
  let fixture: ComponentFixture<Footer>;
  let element: HTMLElement;

  beforeEach(async () => {

    await TestBed.configureTestingModule({

      imports: [Footer],

      providers: [
        provideRouter([])
      ]

    }).compileComponents();

    fixture = TestBed.createComponent(Footer);

    component = fixture.componentInstance;

    element = fixture.nativeElement;

    fixture.detectChanges();

    await fixture.whenStable();

  });


  // ==========================================
  // 1. Component Creation
  // ==========================================

  it('should create', () => {

    expect(component).toBeTruthy();

  });


  it('should render a semantic footer element', () => {

    expect(element.querySelector('footer'))
      .not.toBeNull();

  });


  // ==========================================
  // 2. Portfolio Information
  // ==========================================

  it('should display the portfolio name', () => {

    const name = element.querySelector(
      '.footer-name'
    );

    expect(name?.textContent?.trim())
      .toBe(PORTFOLIO_PROFILE.fullName);

  });


  it('should display the professional title', () => {

    const title = element.querySelector(
      '.footer-professional-title'
    );

    expect(title?.textContent?.trim())
      .toBe(PORTFOLIO_PROFILE.professionalTitle);

  });


  it('should display the portfolio description', () => {

    const description = element.querySelector(
      '.footer-description'
    );

    expect(description?.textContent?.trim())
      .toBe(PORTFOLIO_PROFILE.description);

  });


  it('should display the portfolio initials', () => {

    const brand = element.querySelector(
      '.footer-brand'
    );

    const text = brand?.textContent
      ?.replace(/\s+/g, '');

    expect(text)
      .toBe(`${PORTFOLIO_PROFILE.initials}.`);

  });


  // ==========================================
  // 3. Navigation Links
  // ==========================================

  it('should display six quick navigation links', () => {

    const links = element.querySelectorAll(
      '.footer-navigation-link'
    );

    expect(links.length).toBe(6);

  });


  it('should display the expected navigation labels', () => {

    const links = element.querySelectorAll(
      '.footer-navigation-link'
    );

    const labels = Array.from(links).map(
      link => link.textContent?.trim()
    );

    expect(labels).toEqual([
      'Home',
      'About',
      'Skills',
      'Experience',
      'Projects',
      'Resume'
    ]);

  });


  it('should generate the correct navigation URLs', () => {

    const links = element.querySelectorAll(
      '.footer-navigation-link'
    );

    const routes = Array.from(links).map(
      link => link.getAttribute('href')
    );

    expect(routes).toEqual([
      '/',
      '/about',
      '/skills',
      '/experience',
      '/projects',
      '/resume'
    ]);

  });


  // ==========================================
  // 4. Social Media Links
  // ==========================================

  it('should display all configured social links', () => {

    const links = element.querySelectorAll(
      '.social-link'
    );

    expect(links.length)
      .toBe(SOCIAL_LINKS.length);

  });


  it('should display the correct GitHub URL', () => {

    const github = element.querySelector(
      '.social-link[aria-label="GitHub"]'
    );

    expect(github?.getAttribute('href'))
      .toBe(PORTFOLIO_PROFILE.githubUrl);

  });


  it('should open GitHub in a new browsing context', () => {

    const github = element.querySelector(
      '.social-link[aria-label="GitHub"]'
    );

    expect(github?.getAttribute('target'))
      .toBe('_blank');

  });


  it('should apply secure external link attributes', () => {

    const github = element.querySelector(
      '.social-link[aria-label="GitHub"]'
    );

    const rel = github?.getAttribute('rel');

    expect(rel?.split(/\s+/))
      .toContain('noopener');

    expect(rel?.split(/\s+/))
      .toContain('noreferrer');

  });


  it('should display the correct email link', () => {

    const email = element.querySelector(
      '.social-link[aria-label="Email"]'
    );

    expect(email?.getAttribute('href'))
      .toBe(`mailto:${PORTFOLIO_PROFILE.email}`);

  });


  it('should not apply a new tab target to email', () => {

    const email = element.querySelector(
      '.social-link[aria-label="Email"]'
    );

    expect(email).not.toBeNull();

    expect(email?.getAttribute('target'))
      .toBeNull();

  });


  // ==========================================
  // 5. Contact Information
  // ==========================================

  it('should display the portfolio location', () => {

    const contact = element.querySelector(
      '.contact-information'
    );

    expect(contact?.textContent)
      .toContain(PORTFOLIO_PROFILE.location);

  });


  it('should display the contact page link', () => {

    const contact = element.querySelector(
      '.footer-contact-button'
    );

    expect(contact?.getAttribute('href'))
      .toBe('/contact');

  });


  // ==========================================
  // 6. Technology Stack
  // ==========================================

  it('should display all technology badges', () => {

    const badges = element.querySelectorAll(
      '.technology-badge'
    );

    expect(badges.length)
      .toBe(PORTFOLIO_TECH_STACK.length);

  });


  it('should display the configured technologies', () => {

    const badges = element.querySelectorAll(
      '.technology-badge'
    );

    const technologies = Array.from(badges).map(
      badge => badge.textContent?.trim()
    );

    expect(technologies)
      .toEqual(PORTFOLIO_TECH_STACK);

  });


  // ==========================================
  // 7. Copyright Information
  // ==========================================

  it('should display the current copyright year', () => {

    const copyright = element.querySelector(
      '.copyright-text'
    );

    expect(copyright?.textContent)
      .toContain(String(new Date().getFullYear()));

  });


  it('should display the copyright owner', () => {

    const copyright = element.querySelector(
      '.copyright-text'
    );

    expect(copyright?.textContent)
      .toContain(PORTFOLIO_PROFILE.fullName);

  });


  // ==========================================
  // 8. Accessibility
  // ==========================================

  it('should provide an accessible navigation label', () => {

    const navigation = element.querySelector(
      '.footer-navigation-section'
    );

    expect(navigation?.getAttribute('aria-label'))
      .toBe('Footer navigation');

  });


  it('should provide accessible social link labels', () => {

    const links = element.querySelectorAll(
      '.social-link'
    );

    expect(links.length).toBeGreaterThan(0);

    links.forEach(link => {

      expect(link.getAttribute('aria-label'))
        .toBeTruthy();

    });

  });


  it('should hide decorative social icons from screen readers', () => {

    const icons = element.querySelectorAll(
      '.social-link svg'
    );

    expect(icons.length)
      .toBe(SOCIAL_LINKS.length);

    icons.forEach(icon => {

      expect(icon.getAttribute('aria-hidden'))
        .toBe('true');

    });

  });

});


// ==========================================
// 9. Conditional Rendering
// ==========================================

describe('Footer with pending profile data', () => {

  it('should render safely before profile data arrives', async () => {

    const { NEVER } = await import('rxjs');

    await TestBed.configureTestingModule({

      imports: [Footer],

      providers: [
        provideRouter([]),

        {
          provide: PortfolioService,

          useValue: {
            getProfile: () => NEVER,
            getSocialLinks: () => of([]),
            getTechnologyStack: () => of([])
          }
        }
      ]

    }).compileComponents();

    const fixture = TestBed.createComponent(Footer);

    fixture.detectChanges();

    const element: HTMLElement = fixture.nativeElement;

    expect(element.querySelector('footer'))
      .not.toBeNull();

    expect(element.querySelector('.footer-name'))
      .toBeNull();

    expect(element.querySelector('.copyright-text'))
      .toBeNull();

    expect(element.querySelectorAll('.social-link').length)
      .toBe(0);

  });

});
