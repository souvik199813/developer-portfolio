
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { App } from './app';

describe('App', () => {

  // ========================================
  // 1. Test Configuration
  // ========================================

  beforeEach(async () => {

    await TestBed.configureTestingModule({

      imports: [App],

      providers: [
        provideRouter([])
      ]

    }).compileComponents();

  });


  // ========================================
  // 2. Application Creation Test
  // ========================================

  it('should create the application', () => {

    const fixture = TestBed.createComponent(App);

    const app = fixture.componentInstance;

    expect(app).toBeTruthy();

  });


  // ========================================
  // 3. Root Router Outlet Test
  // ========================================

  it('should render the root router outlet', async () => {

    const fixture = TestBed.createComponent(App);

    fixture.detectChanges();

    await fixture.whenStable();

    const compiled = fixture.nativeElement as HTMLElement;

    expect(
      compiled.querySelector('router-outlet')
    ).not.toBeNull();

  });

});
