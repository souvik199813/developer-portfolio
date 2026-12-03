
import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import { ThemeToggle } from './theme-toggle';
import { ThemeService } from '../../../core/services/theme';

describe('ThemeToggle', () => {

  let component: ThemeToggle;
  let fixture: ComponentFixture<ThemeToggle>;
  let themeService: ThemeService;

  beforeEach(async () => {

    localStorage.removeItem('portfolio-theme');

    await TestBed.configureTestingModule({
      imports: [ThemeToggle]
    }).compileComponents();

    themeService = TestBed.inject(ThemeService);

    fixture = TestBed.createComponent(ThemeToggle);
    component = fixture.componentInstance;

    fixture.detectChanges();
  });

  afterEach(() => {

    TestBed.resetTestingModule();

    localStorage.removeItem('portfolio-theme');

    document.documentElement.removeAttribute('data-theme');
  });

  function getButton(): HTMLButtonElement {
    return fixture.nativeElement.querySelector('button');
  }

  // Test 1: Component creation
  it('should create the component', () => {

    expect(component).toBeTruthy();
  });

  // Test 2: Button rendering
  it('should render the theme toggle button', () => {

    const button = getButton();

    expect(button).toBeTruthy();
    expect(button.type).toBe('button');
  });

  // Test 3: Sun icon in dark mode
  it('should render the sun icon in dark mode', () => {

    themeService.setTheme('dark');

    fixture.detectChanges();

    const sunIcon =
      fixture.nativeElement.querySelector('svg.sun-icon');

    const moonIcon =
      fixture.nativeElement.querySelector('svg.moon-icon');

    expect(sunIcon).toBeTruthy();
    expect(moonIcon).toBeNull();
  });

  // Test 4: Moon icon in light mode
  it('should render the moon icon in light mode', () => {

    themeService.setTheme('light');

    fixture.detectChanges();

    const moonIcon =
      fixture.nativeElement.querySelector('svg.moon-icon');

    const sunIcon =
      fixture.nativeElement.querySelector('svg.sun-icon');

    expect(moonIcon).toBeTruthy();
    expect(sunIcon).toBeNull();
  });

  // Test 5: Dark to light
  it('should switch from dark to light on button click', () => {

    themeService.setTheme('dark');

    fixture.detectChanges();

    getButton().click();

    fixture.detectChanges();

    expect(themeService.theme()).toBe('light');
  });

  // Test 6: Light to dark
  it('should switch from light to dark on button click', () => {

    themeService.setTheme('light');

    fixture.detectChanges();

    getButton().click();

    fixture.detectChanges();

    expect(themeService.theme()).toBe('dark');
  });

  // Test 7: Dark mode accessibility
  it('should provide the correct aria-label in dark mode', () => {

    themeService.setTheme('dark');

    fixture.detectChanges();

    expect(getButton().getAttribute('aria-label'))
      .toBe('Switch to light mode');
  });

  // Test 8: Light mode accessibility
  it('should provide the correct aria-label in light mode', () => {

    themeService.setTheme('light');

    fixture.detectChanges();

    expect(getButton().getAttribute('aria-label'))
      .toBe('Switch to dark mode');
  });

  // Test 9: Decorative SVG accessibility
  it('should hide the decorative SVG from screen readers', () => {

    themeService.setTheme('dark');

    fixture.detectChanges();

    const icon =
      fixture.nativeElement.querySelector('svg');

    expect(icon).toBeTruthy();

    expect(icon.getAttribute('aria-hidden'))
      .toBe('true');
  });

  // Test 10: Theme persistence
  it('should persist the selected theme after clicking', () => {

    themeService.setTheme('dark');

    fixture.detectChanges();

    getButton().click();

    fixture.detectChanges();

    TestBed.tick();

    expect(localStorage.getItem('portfolio-theme'))
      .toBe('light');

    expect(document.documentElement.getAttribute('data-theme'))
      .toBe('light');
  });
});
