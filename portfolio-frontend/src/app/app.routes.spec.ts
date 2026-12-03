
import { TestBed } from '@angular/core/testing';

import {
  provideRouter,
  Router
} from '@angular/router';

import {
  RouterTestingHarness
} from '@angular/router/testing';

import { Title } from '@angular/platform-browser';

import { routes } from './app.routes';

import {
  PublicLayout
} from './layouts/public-layout/public-layout';

import {
  PORTFOLIO_PROFILE
} from './core/constants/portfolio.constants';


// ==========================================
// Application Route Integration Test Suite
// ==========================================

describe('Application Routes Integration', () => {

  let harness: RouterTestingHarness;

  let router: Router;

  let titleService: Title;


  // ========================================
  // Test Configuration
  // ========================================

  beforeEach(async () => {

    await TestBed.configureTestingModule({

      providers: [
        provideRouter(routes)
      ]

    }).compileComponents();

    router = TestBed.inject(Router);

    titleService = TestBed.inject(Title);

    harness = await RouterTestingHarness.create();

  });


  // ========================================
  // Helper Method
  // ========================================

  async function navigateToHome(): Promise<HTMLElement> {

    await harness.navigateByUrl('/');

    const element = harness.routeNativeElement;

    if (!element) {

      throw new Error(
        'Home route did not render an element'
      );

    }

    return element;

  }


  // ========================================
  // 1. Home Route Navigation
  // ========================================

  it('should navigate to the home route', async () => {

    await navigateToHome();

    expect(router.url).toBe('/');

  });


  // ========================================
  // 2. PublicLayout Activation
  // ========================================

  it('should activate the public layout', async () => {

    const layout = await harness.navigateByUrl(
      '/',
      PublicLayout
    );

    expect(layout).toBeInstanceOf(PublicLayout);

  });


  // ========================================
  // 3. Navbar Integration
  // ========================================

  it('should render the navbar', async () => {

    const element = await navigateToHome();

    expect(
      element.querySelector('app-navbar')
    ).not.toBeNull();

  });


  // ========================================
  // 4. Footer Integration
  // ========================================

  it('should render the footer', async () => {

    const element = await navigateToHome();

    expect(
      element.querySelector('app-footer')
    ).not.toBeNull();

  });


  // ========================================
  // 5. Home Component Integration
  // ========================================

  it('should render the home component', async () => {

    const element = await navigateToHome();

    expect(
      element.querySelector('app-home')
    ).not.toBeNull();

  });


  // ========================================
  // 6. Nested Router Outlet Integration
  // ========================================

  it('should render home inside the main content area', async () => {

    const element = await navigateToHome();

    expect(
      element.querySelector(
        'main#main-content app-home'
      )
    ).not.toBeNull();

  });


  // ========================================
  // 7. Portfolio Profile Integration
  // ========================================

  it('should display the portfolio owner name', async () => {

    const element = await navigateToHome();

    const heading = element.querySelector(
      'app-home h1'
    );

    expect(heading?.textContent?.trim())
      .toBe(PORTFOLIO_PROFILE.fullName);

  });


  // ========================================
  // 8. Unique Main Heading
  // ========================================

  it('should render only one h1 heading', async () => {

    const element = await navigateToHome();

    expect(
      element.querySelectorAll('h1').length
    ).toBe(1);

  });


  // ========================================
  // 9. Unique Navbar
  // ========================================

  it('should render only one navbar', async () => {

    const element = await navigateToHome();

    expect(
      element.querySelectorAll('app-navbar').length
    ).toBe(1);

  });


  // ========================================
  // 10. Unique Footer
  // ========================================

  it('should render only one footer', async () => {

    const element = await navigateToHome();

    expect(
      element.querySelectorAll('app-footer').length
    ).toBe(1);

  });


  // ========================================
  // 11. Document Title
  // ========================================

  it('should set the correct document title', async () => {

    await navigateToHome();

    expect(titleService.getTitle()).toBe(
      'Home | Souvik Dutta - Java Full Stack Developer'
    );

  });


  // ========================================
  // 12. Wildcard Route Redirection
  // ========================================

  it('should redirect an unknown route to home', async () => {

    await harness.navigateByUrl(
      '/unknown-portfolio-page'
    );

    expect(router.url).toBe('/');

    expect(
      harness.routeNativeElement
        ?.querySelector('app-home')
    ).not.toBeNull();

  });

});
