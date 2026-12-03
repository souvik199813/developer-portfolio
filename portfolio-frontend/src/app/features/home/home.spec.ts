
import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import {
  NEVER,
  of,
  Subject
} from 'rxjs';

import { Home } from './home';

import { PortfolioService } from '../../core/services/portfolio';

import { PORTFOLIO_PROFILE } from '../../core/constants/portfolio.constants';

import type { PortfolioProfile } from '../../core/models/portfolio.model';


// ==========================================
// 1. Main Home Component Test Suite
// ==========================================

describe('Home', () => {

  let component: Home;

  let fixture: ComponentFixture<Home>;

  let element: HTMLElement;


  // ========================================
  // Test Setup
  // ========================================

  beforeEach(async () => {

    await TestBed.configureTestingModule({

      imports: [Home]

    }).compileComponents();

    fixture = TestBed.createComponent(Home);

    component = fixture.componentInstance;

    element = fixture.nativeElement;

    fixture.detectChanges();

    await fixture.whenStable();

  });


  // ========================================
  // Helper Method
  // ========================================

  function getText(selector: string): string {

    return element.querySelector(selector)
      ?.textContent
      ?.trim() ?? '';

  }


  // ========================================
  // 1. Component Creation and Structure
  // ========================================

  it('should create the Home component', () => {

    expect(component).toBeTruthy();

  });


  it('should render the Home section', () => {

    expect(
      element.querySelector('section.home-section')
    ).not.toBeNull();

  });


  // ========================================
  // 2. Profile Data Rendering
  // ========================================

  it('should display the hero greeting', () => {

    expect(
      getText('.hero-greeting')
    ).toBe("Hello, I'm");

  });


  it('should display the portfolio owner name', () => {

    expect(
      getText('h1.hero-name')
    ).toBe(PORTFOLIO_PROFILE.fullName);

  });


  it('should display the professional title', () => {

    expect(
      getText('.hero-title')
    ).toBe(PORTFOLIO_PROFILE.professionalTitle);

  });


  it('should display the profile description', () => {

    expect(
      getText('.hero-description')
    ).toBe(PORTFOLIO_PROFILE.description);

  });


  // ========================================
  // 3. Technology Cards
  // ========================================

  it('should render three technology cards', () => {

    const cards = element.querySelectorAll(
      'article.technology-card'
    );

    expect(cards.length).toBe(3);

  });


  it('should display the correct technology titles', () => {

    const titles = Array.from(

      element.querySelectorAll(
        '.technology-title'
      )

    ).map(title => title.textContent?.trim());

    expect(titles).toEqual([
      'Java 17',
      'Spring Boot',
      'Angular'
    ]);

  });


  it('should display the correct technology descriptions', () => {

    const descriptions = Array.from(

      element.querySelectorAll(
        '.technology-description'
      )

    ).map(description =>
      description.textContent?.trim()
    );

    expect(descriptions).toEqual([

      'Core Java Development',

      'Backend and REST API Development',

      'Frontend Application Development'

    ]);

  });


  it('should render an icon for every technology card', () => {

    const cards = Array.from(

      element.querySelectorAll(
        '.technology-card'
      )

    );

    expect(cards.length).toBe(3);

    cards.forEach(card => {

      expect(
        card.querySelector('.technology-icon svg')
      ).not.toBeNull();

    });

  });


  // ========================================
  // 4. Accessibility
  // ========================================

  it('should render exactly one main heading', () => {

    expect(
      element.querySelectorAll('h1').length
    ).toBe(1);

  });


  it('should associate the technology section with its heading', () => {

    const section = element.querySelector(
      '.technology-section'
    );

    const heading = element.querySelector(
      '#technology-heading'
    );

    expect(section).not.toBeNull();

    expect(heading).not.toBeNull();

    expect(
      section?.getAttribute('aria-labelledby')
    ).toBe('technology-heading');

    expect(
      heading?.textContent?.trim()
    ).toBe('Core Technologies');

  });


  it('should hide decorative icons from screen readers', () => {

    const icons = Array.from(

      element.querySelectorAll(
        '.technology-icon svg'
      )

    );

    expect(icons.length).toBe(3);

    icons.forEach(icon => {

      expect(
        icon.getAttribute('aria-hidden')
      ).toBe('true');

    });

  });

});


// ==========================================
// 2. PortfolioService Integration Tests
// ==========================================

describe('Home with mocked PortfolioService', () => {

  let fixture: ComponentFixture<Home>;

  let element: HTMLElement;


  const MOCK_PROFILE: PortfolioProfile = {

    ...PORTFOLIO_PROFILE,

    fullName: 'Test Developer',

    professionalTitle: 'Test Full Stack Developer',

    description: 'Test portfolio description.'

  };


  beforeEach(async () => {

    await TestBed.configureTestingModule({

      imports: [Home],

      providers: [

        {
          provide: PortfolioService,

          useValue: {

            getProfile: () => of(MOCK_PROFILE)

          }
        }

      ]

    }).compileComponents();

    fixture = TestBed.createComponent(Home);

    element = fixture.nativeElement;

    fixture.detectChanges();

    await fixture.whenStable();

  });


  it('should render the name provided by PortfolioService', () => {

    expect(

      element.querySelector('h1')
        ?.textContent
        ?.trim()

    ).toBe(MOCK_PROFILE.fullName);

  });


  it('should render the title and description provided by PortfolioService', () => {

    expect(

      element.querySelector('.hero-title')
        ?.textContent
        ?.trim()

    ).toBe(MOCK_PROFILE.professionalTitle);


    expect(

      element.querySelector('.hero-description')
        ?.textContent
        ?.trim()

    ).toBe(MOCK_PROFILE.description);

  });

});


// ==========================================
// 3. Initial State Test
// ==========================================

describe('Home without initial profile data', () => {

  it('should render safely before profile data arrives', async () => {

    await TestBed.configureTestingModule({

      imports: [Home],

      providers: [

        {
          provide: PortfolioService,

          useValue: {

            getProfile: () => NEVER

          }
        }

      ]

    }).compileComponents();


    const fixture = TestBed.createComponent(Home);

    fixture.detectChanges();

    await fixture.whenStable();


    const element: HTMLElement =
      fixture.nativeElement;


    expect(
      element.querySelector('.hero-content')
    ).toBeNull();


    expect(
      element.querySelectorAll('.technology-card').length
    ).toBe(3);

  });

});


// ==========================================
// 4. Reactive Profile Update Test
// ==========================================

describe('Home reactive profile rendering', () => {

  it('should update the view when profile data changes', async () => {

    const profileSubject =
      new Subject<PortfolioProfile>();


    await TestBed.configureTestingModule({

      imports: [Home],

      providers: [

        {
          provide: PortfolioService,

          useValue: {

            getProfile: () =>
              profileSubject.asObservable()

          }
        }

      ]

    }).compileComponents();


    const fixture = TestBed.createComponent(Home);

    const element: HTMLElement =
      fixture.nativeElement;


    fixture.detectChanges();

    await fixture.whenStable();


    // Initially no profile data

    expect(
      element.querySelector('.hero-content')
    ).toBeNull();


    // Emit the initial profile

    profileSubject.next(PORTFOLIO_PROFILE);

    fixture.detectChanges();

    await fixture.whenStable();


    expect(

      element.querySelector('h1')
        ?.textContent
        ?.trim()

    ).toBe(PORTFOLIO_PROFILE.fullName);


    // Emit updated profile data

    const updatedProfile: PortfolioProfile = {

      ...PORTFOLIO_PROFILE,

      fullName: 'Updated Developer'

    };


    profileSubject.next(updatedProfile);

    fixture.detectChanges();

    await fixture.whenStable();


    expect(

      element.querySelector('h1')
        ?.textContent
        ?.trim()

    ).toBe('Updated Developer');


    profileSubject.complete();

  });

});
