import { TestBed } from '@angular/core/testing';
import { ThemeService } from './theme';

describe('ThemeService', () => {

  let service: ThemeService;

  const storageKey = 'portfolio-theme';

  beforeEach(() => {

    localStorage.removeItem(storageKey);

    TestBed.configureTestingModule({});

  });

  afterEach(() => {

    TestBed.resetTestingModule();

    localStorage.removeItem(storageKey);

    document.documentElement.removeAttribute('data-theme');

  });

  // TC01: Service creation
  it('should be created', () => {

    service = TestBed.inject(ThemeService);

    expect(service).toBeTruthy();

  });

  // TC02: Set dark theme
  it('should set dark theme', () => {

    service = TestBed.inject(ThemeService);

    service.setTheme('dark');

    expect(service.theme()).toBe('dark');

  });

  // TC03: Set light theme
  it('should set light theme', () => {

    service = TestBed.inject(ThemeService);

    service.setTheme('light');

    expect(service.theme()).toBe('light');

  });

  // TC04: Toggle dark to light
  it('should toggle dark theme to light theme', () => {

    service = TestBed.inject(ThemeService);

    service.setTheme('dark');

    service.toggleTheme();

    expect(service.theme()).toBe('light');

  });

  // TC05: Toggle light to dark
  it('should toggle light theme to dark theme', () => {

    service = TestBed.inject(ThemeService);

    service.setTheme('light');

    service.toggleTheme();

    expect(service.theme()).toBe('dark');

  });

  // TC06: Computed dark mode
  it('should return true when dark mode is active', () => {

    service = TestBed.inject(ThemeService);

    service.setTheme('dark');

    expect(service.isDarkMode()).toBe(true);

  });

  // TC07: Computed light mode
  it('should return false when light mode is active', () => {

    service = TestBed.inject(ThemeService);

    service.setTheme('light');

    expect(service.isDarkMode()).toBe(false);

  });

  // TC08: Apply dark theme to HTML
  it('should apply dark theme to the document', () => {

    service = TestBed.inject(ThemeService);

    service.setTheme('dark');

    TestBed.tick();

    expect(
      document.documentElement.getAttribute('data-theme')
    ).toBe('dark');

  });

  // TC09: Apply light theme to HTML
  it('should apply light theme to the document', () => {

    service = TestBed.inject(ThemeService);

    service.setTheme('light');

    TestBed.tick();

    expect(
      document.documentElement.getAttribute('data-theme')
    ).toBe('light');

  });

  // TC10: Persist theme preference
  it('should save theme preference in localStorage', () => {

    service = TestBed.inject(ThemeService);

    service.setTheme('dark');

    TestBed.tick();

    expect(
      localStorage.getItem(storageKey)
    ).toBe('dark');

  });

  // TC11: Restore saved theme
  it('should restore previously saved theme', () => {

    localStorage.setItem(storageKey, 'dark');

    service = TestBed.inject(ThemeService);

    expect(service.theme()).toBe('dark');

  });

  // TC12: Handle invalid saved theme
  it('should ignore invalid saved theme values', () => {

    localStorage.setItem(storageKey, 'invalid');

    service = TestBed.inject(ThemeService);

    expect(['dark', 'light']).toContain(
      service.theme()
    );

  });

});