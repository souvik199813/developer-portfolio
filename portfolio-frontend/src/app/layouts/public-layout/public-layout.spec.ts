
import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import { provideRouter } from '@angular/router';

import { PublicLayout } from './public-layout';


// ==========================================
// Public Layout Test Suite
// ==========================================

describe('PublicLayout', () => {

  let component: PublicLayout;

  let fixture: ComponentFixture<PublicLayout>;

  let element: HTMLElement;


  // ========================================
  // Test Configuration
  // ========================================

  beforeEach(async () => {

    await TestBed.configureTestingModule({

      imports: [
        PublicLayout
      ],

      providers: [
        provideRouter([])
      ]

    }).compileComponents();

    fixture = TestBed.createComponent(PublicLayout);

    component = fixture.componentInstance;

    element = fixture.nativeElement;

    fixture.detectChanges();

    await fixture.whenStable();

  });


  // ========================================
  // 1. Component Creation
  // ========================================

  it('should create the public layout', () => {

    expect(component).toBeTruthy();

  });


  // ========================================
  // 2. Navbar Rendering
  // ========================================

  it('should render the navbar', () => {

    expect(
      element.querySelector('app-navbar')
    ).not.toBeNull();

  });


  // ========================================
  // 3. Footer Rendering
  // ========================================

  it('should render the footer', () => {

    expect(
      element.querySelector('app-footer')
    ).not.toBeNull();

  });


  // ========================================
  // 4. Main Content Area
  // ========================================

  it('should render the main content area', () => {

    expect(
      element.querySelector('main#main-content')
    ).not.toBeNull();

  });


  // ========================================
  // 5. Nested Router Outlet
  // ========================================

  it('should render the router outlet inside main content', () => {

    expect(
      element.querySelector(
        'main#main-content router-outlet'
      )
    ).not.toBeNull();

  });


  // ========================================
  // 6. Layout Element Order
  // ========================================

  it('should render layout elements in the correct order', () => {

    const childElements = Array.from(
      element.children
    ).map(child => child.tagName.toLowerCase());

    expect(childElements).toEqual([
      'a',
      'app-navbar',
      'main',
      'app-footer',
      'app-back-to-top'
    ]);

  });


  // ========================================
  // 7. Skip Link Rendering
  // ========================================

  it('should render the accessibility skip link', () => {

    expect(
      element.querySelector('a.skip-link')
    ).not.toBeNull();

  });


  // ========================================
  // 8. Skip Link Accessible Text
  // ========================================

  it('should display the correct skip link text', () => {

    const skipLink = element.querySelector(
      'a.skip-link'
    );

    expect(
      skipLink?.textContent?.trim()
    ).toBe('Skip to main content');

  });


  // ========================================
  // 9. Skip Link Destination
  // ========================================

  it('should link to the main content area', () => {

    const skipLink = element.querySelector(
      'a.skip-link'
    );

    expect(
      skipLink?.getAttribute('href')
    ).toBe('#main-content');

  });


  // ========================================
  // 10. Main Content Focusability
  // ========================================

  it('should allow the main content to receive focus', () => {

    const mainContent = element.querySelector(
      'main#main-content'
    );

    expect(
      mainContent?.getAttribute('tabindex')
    ).toBe('-1');

  });


  // ========================================
  // 11. Skip Link Position
  // ========================================

  it('should render the skip link before navigation', () => {

    expect(
      element.firstElementChild?.matches(
        'a.skip-link'
      )
    ).toBe(true);

  });


  // ========================================
  // 12. Skip Link Target Verification
  // ========================================

  it('should have a valid skip link target', () => {

    const skipLink = element.querySelector(
      'a.skip-link'
    );

    const target = skipLink?.getAttribute('href');

    expect(target).toBe('#main-content');

    expect(
      element.querySelector(target!)
    ).not.toBeNull();

  });

});
