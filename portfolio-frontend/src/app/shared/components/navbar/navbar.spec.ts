import {
  Component,
  provideZonelessChangeDetection
} from '@angular/core';

import {
  ComponentFixture,
  TestBed
} from '@angular/core/testing';

import {
  provideRouter,
  Router,
  Routes
} from '@angular/router';

import { Navbar } from './navbar';

import {
  NAVIGATION_ITEMS,
  PRIMARY_NAVIGATION,
  SECONDARY_NAVIGATION,
  ACTION_NAVIGATION
} from '../../../core/constants/navigation.constants';


// ==========================================
// Mock Page Component
// ==========================================

@Component({
  standalone: true,
  template: ''
})
class MockPage {}


// ==========================================
// Mock Application Routes
// ==========================================

const TEST_ROUTES: Routes = [

  {
    path: '',
    pathMatch: 'full',
    component: MockPage
  },

  {
    path: 'projects/:id',
    component: MockPage
  },
  { path: 'blog/:slug', component: MockPage },

  ...NAVIGATION_ITEMS
    .filter(item => item.route !== '/')
    .map(item => ({
      path: item.route.replace(/^\//, ''),
      component: MockPage
    }))

];


// ==========================================
// Navbar Test Suite
// ==========================================

describe('Navbar', () => {

  let component: Navbar;

  let fixture: ComponentFixture<Navbar>;

  let element: HTMLElement;

  let router: Router;


  // ========================================
  // Test Setup
  // ========================================

  beforeEach(async () => {

    await TestBed.configureTestingModule({

      imports: [Navbar],

      providers: [

        provideRouter(TEST_ROUTES),

        provideZonelessChangeDetection()

      ]

    }).compileComponents();

    router = TestBed.inject(Router);

    fixture = TestBed.createComponent(Navbar);

    component = fixture.componentInstance;

    element = fixture.nativeElement;

    fixture.detectChanges();

    await fixture.whenStable();

  });


  // ========================================
  // Helper Methods
  // ========================================

  function getElement<T extends HTMLElement>(
    selector: string
  ): T {

    const result = element.querySelector<T>(
      selector
    );

    if (!result) {

      throw new Error(
        `Element not found: ${selector}`
      );

    }

    return result;

  }


  async function click(
    selector: string
  ): Promise<void> {

    getElement<HTMLElement>(selector).click();

    fixture.detectChanges();

    await fixture.whenStable();

  }


  async function navigate(
    url: string
  ): Promise<void> {

    await router.navigateByUrl(url);

    fixture.detectChanges();

    await fixture.whenStable();

  }


 
function isMoreMenuHidden(): boolean {

  return getElement<HTMLElement>(
    '#more-navigation'
  ).hasAttribute('hidden');

}


function isMobileMenuHidden(): boolean {

  return getElement<HTMLElement>(
    '#mobile-navigation'
  ).hasAttribute('hidden');

}



  // ========================================
  // 1. Component Creation and Structure
  // ========================================

  it('should create the Navbar component', () => {

    expect(component).toBeTruthy();

  });


  it('should render a semantic header element', () => {

    expect(
      element.querySelector('header.navbar')
    ).not.toBeNull();

  });


  it('should render the ThemeToggle component', () => {

    expect(
      element.querySelector('app-theme-toggle')
    ).not.toBeNull();

  });


  // ========================================
  // 2. Brand and Navigation Links
  // ========================================

  it('should display the portfolio brand', () => {

    const brand = getElement<HTMLElement>(
      '.brand-logo'
    );

    expect(
      brand.textContent?.replace(/\s+/g, '')
    ).toBe('SD.');

  });


  it('should link the brand to the Home route', () => {

    const brand = getElement<HTMLAnchorElement>(
      '.navbar-brand'
    );

    expect(
      brand.getAttribute('href')
    ).toBe('/');

  });


  it('should render all primary navigation links', () => {

    const links = Array.from(
      element.querySelectorAll<HTMLAnchorElement>(
        '.desktop-navigation a.nav-link'
      )
    );

    expect(
      links.map(link => ({
        label: link.textContent?.trim(),
        route: link.getAttribute('href')
      }))
    ).toEqual(

      PRIMARY_NAVIGATION.map(item => ({
        label: item.label,
        route: item.route
      }))

    );

  });


  it('should render all secondary navigation links', () => {

    const links = Array.from(
      element.querySelectorAll<HTMLAnchorElement>(
        '.dropdown-link'
      )
    );

    expect(
      links.map(link => ({
        label: link.textContent?.trim(),
        route: link.getAttribute('href')
      }))
    ).toEqual(

      SECONDARY_NAVIGATION.map(item => ({
        label: item.label,
        route: item.route
      }))

    );

  });


  it('should render all action navigation links', () => {

    const links = Array.from(
      element.querySelectorAll<HTMLAnchorElement>(
        '.contact-button'
      )
    );

    expect(
      links.map(link => ({
        label: link.textContent?.trim(),
        route: link.getAttribute('href')
      }))
    ).toEqual(

      ACTION_NAVIGATION.map(item => ({
        label: item.label,
        route: item.route
      }))

    );

  });


  it('should render all mobile navigation links', () => {

    const links = Array.from(
      element.querySelectorAll<HTMLAnchorElement>(
        '.mobile-nav-link'
      )
    );

    expect(
      links.map(link => ({
        label: link.textContent?.trim(),
        route: link.getAttribute('href')
      }))
    ).toEqual(

      NAVIGATION_ITEMS.map(item => ({
        label: item.label,
        route: item.route
      }))

    );

  });


  // ========================================
  // 3. More Dropdown Functionality
  // ========================================

  it('should keep the More dropdown closed initially', () => {

    expect(isMoreMenuHidden()).toBe(true);

  });


  it('should open the More dropdown when clicked', async () => {

    await click('.more-menu-button');

    expect(isMoreMenuHidden()).toBe(false);

  });


  it('should close the More dropdown on second click', async () => {

    await click('.more-menu-button');

    await click('.more-menu-button');

    expect(isMoreMenuHidden()).toBe(true);

  });


  it('should update the More button open class', async () => {

    const button = getElement<HTMLButtonElement>(
      '.more-menu-button'
    );

    expect(
      button.classList.contains('menu-open')
    ).toBe(false);

    await click('.more-menu-button');

    expect(
      button.classList.contains('menu-open')
    ).toBe(true);

    await click('.more-menu-button');

    expect(
      button.classList.contains('menu-open')
    ).toBe(false);

  });


  // ========================================
  // 4. Mobile Menu Functionality
  // ========================================

  it('should keep the mobile menu closed initially', () => {

    expect(isMobileMenuHidden()).toBe(true);

  });


  it('should open the mobile menu when clicked', async () => {

    await click('.mobile-menu-button');

    expect(isMobileMenuHidden()).toBe(false);

  });


  it('should close the mobile menu on second click', async () => {

    await click('.mobile-menu-button');

    await click('.mobile-menu-button');

    expect(isMobileMenuHidden()).toBe(true);

  });


  it('should apply the mobile contact link class', () => {

    const contact = getElement<HTMLAnchorElement>(
      '.mobile-contact-link'
    );

    expect(
      contact.textContent?.trim()
    ).toBe('Contact');

    expect(
      contact.getAttribute('href')
    ).toBe('/contact');

  });


  // ========================================
  // 5. Menu Coordination and Closing
  // ========================================

  it('should close More when opening the mobile menu', async () => {

    await click('.more-menu-button');

    expect(isMoreMenuHidden()).toBe(false);

    await click('.mobile-menu-button');

    expect(isMoreMenuHidden()).toBe(true);

    expect(isMobileMenuHidden()).toBe(false);

  });


  it('should close the mobile menu when opening More', async () => {

    await click('.mobile-menu-button');

    expect(isMobileMenuHidden()).toBe(false);

    await click('.more-menu-button');

    expect(isMobileMenuHidden()).toBe(true);

    expect(isMoreMenuHidden()).toBe(false);

  });


  it('should close menus when clicking the brand', async () => {

    await click('.more-menu-button');

    await click('.navbar-brand');

    expect(isMoreMenuHidden()).toBe(true);

    expect(isMobileMenuHidden()).toBe(true);

  });


  it('should close menus after selecting a navigation link', async () => {

    await click('.more-menu-button');

    await click('.dropdown-link');

    expect(isMoreMenuHidden()).toBe(true);

    await click('.mobile-menu-button');

    await click('.mobile-nav-link');

    expect(isMobileMenuHidden()).toBe(true);

  });


  it('should close either menu when Escape is pressed', async () => {

    const header = getElement<HTMLElement>(
      'header.navbar'
    );

    await click('.more-menu-button');

    header.dispatchEvent(

      new KeyboardEvent('keydown', {
        key: 'Escape',
        bubbles: true
      })

    );

    fixture.detectChanges();

    await fixture.whenStable();

    expect(isMoreMenuHidden()).toBe(true);

    await click('.mobile-menu-button');

    header.dispatchEvent(

      new KeyboardEvent('keydown', {
        key: 'Escape',
        bubbles: true
      })

    );

    fixture.detectChanges();

    await fixture.whenStable();

    expect(isMobileMenuHidden()).toBe(true);

  });


  // ========================================
  // 6. Accessibility
  // ========================================

  it('should provide accessible navigation labels', () => {

    const brand = getElement<HTMLElement>(
      '.navbar-brand'
    );

    const desktop = getElement<HTMLElement>(
      '.desktop-navigation'
    );

    const mobile = getElement<HTMLElement>(
      '.mobile-navigation'
    );

    expect(
      brand.getAttribute('aria-label')
    ).toBe('Souvik Dutta - Home');

    expect(
      desktop.getAttribute('aria-label')
    ).toBe('Primary navigation');

    expect(
      mobile.getAttribute('aria-label')
    ).toBe('Mobile navigation');

  });


  it('should update More dropdown accessibility attributes', async () => {

    const button = getElement<HTMLButtonElement>(
      '.more-menu-button'
    );

    expect(button.type).toBe('button');

    expect(
      button.getAttribute('aria-controls')
    ).toBe('more-navigation');

    expect(
      button.getAttribute('aria-expanded')
    ).toBe('false');

    await click('.more-menu-button');

    expect(
      button.getAttribute('aria-expanded')
    ).toBe('true');

    await click('.more-menu-button');

    expect(
      button.getAttribute('aria-expanded')
    ).toBe('false');

  });


  it('should update mobile menu accessibility attributes', async () => {

    const button = getElement<HTMLButtonElement>(
      '.mobile-menu-button'
    );

    expect(button.type).toBe('button');

    expect(
      button.getAttribute('aria-controls')
    ).toBe('mobile-navigation');

    expect(
      button.getAttribute('aria-label')
    ).toBe('Open navigation menu');

    expect(
      button.getAttribute('aria-expanded')
    ).toBe('false');

    await click('.mobile-menu-button');

    expect(
      button.getAttribute('aria-label')
    ).toBe('Close navigation menu');

    expect(
      button.getAttribute('aria-expanded')
    ).toBe('true');

    await click('.mobile-menu-button');

    expect(
      button.getAttribute('aria-label')
    ).toBe('Open navigation menu');

    expect(
      button.getAttribute('aria-expanded')
    ).toBe('false');

  });


  it('should hide decorative navigation icons from screen readers', async () => {

    const dropdownIcon = element.querySelector(
      '.more-menu-button svg'
    );

    expect(dropdownIcon).not.toBeNull();

    expect(
      dropdownIcon?.getAttribute('aria-hidden')
    ).toBe('true');

    const hamburgerIcon = element.querySelector(
      '.mobile-menu-button svg'
    );

    expect(hamburgerIcon).not.toBeNull();

    expect(
      hamburgerIcon?.getAttribute('aria-hidden')
    ).toBe('true');

    await click('.mobile-menu-button');

    const closeIcon = element.querySelector(
      '.mobile-menu-button svg'
    );

    expect(closeIcon).not.toBeNull();

    expect(
      closeIcon?.getAttribute('aria-hidden')
    ).toBe('true');

  });


  // ========================================
  // 7. Active Route Highlighting
  // ========================================

  it('should highlight the Home link on the Home route', async () => {

    await navigate('/');

    const home = getElement<HTMLAnchorElement>(
      '.desktop-navigation a[href="/"]'
    );

    expect(
      home.classList.contains('active')
    ).toBe(true);

    expect(
      home.getAttribute('aria-current')
    ).toBe('page');

  });


  it('should highlight About and remove Home active state', async () => {

    await navigate('/about');

    const about = getElement<HTMLAnchorElement>(
      '.desktop-navigation a[href="/about"]'
    );

    const home = getElement<HTMLAnchorElement>(
      '.desktop-navigation a[href="/"]'
    );

    expect(
      about.classList.contains('active')
    ).toBe(true);

    expect(
      about.getAttribute('aria-current')
    ).toBe('page');

    expect(
      home.classList.contains('active')
    ).toBe(false);

    expect(
      home.getAttribute('aria-current')
    ).toBeNull();

  });


  it('should keep Projects active on a project details route', async () => {

    await navigate('/projects/123');

    const projects = getElement<HTMLAnchorElement>(
      '.desktop-navigation a[href="/projects"]'
    );

    expect(
      projects.classList.contains('active')
    ).toBe(true);

    expect(
      projects.getAttribute('aria-current')
    ).toBe('page');

  });


  // 8. Outside Click Dismissal
  describe('Outside Click Dismissal', () => {
    async function clickOutside(): Promise<void> {
      document.body.dispatchEvent(new MouseEvent('click', {
        bubbles: true,
        cancelable: true
      }));
      fixture.detectChanges();
      await fixture.whenStable();
    }

    it('should close More when clicking outside Navbar', async () => {
      await click('.more-menu-button');
      expect(isMoreMenuHidden()).toBe(false);
      await clickOutside();
      expect(isMoreMenuHidden()).toBe(true);
    });

    it('should close mobile navigation when clicking outside Navbar', async () => {
      await click('.mobile-menu-button');
      expect(isMobileMenuHidden()).toBe(false);
      await clickOutside();
      expect(isMobileMenuHidden()).toBe(true);
    });

    it('should keep More open when clicking inside Navbar', async () => {
      await click('.more-menu-button');
      expect(isMoreMenuHidden()).toBe(false);
      await click('header.navbar');
      expect(isMoreMenuHidden()).toBe(false);
    });

    it('should keep mobile navigation open when clicking inside Navbar', async () => {
      await click('.mobile-menu-button');
      expect(isMobileMenuHidden()).toBe(false);
      await click('header.navbar');
      expect(isMobileMenuHidden()).toBe(false);
    });

    it('should keep both menus closed when clicking outside', async () => {
      expect(isMoreMenuHidden()).toBe(true);
      expect(isMobileMenuHidden()).toBe(true);
      await clickOutside();
      expect(isMoreMenuHidden()).toBe(true);
      expect(isMobileMenuHidden()).toBe(true);
    });

    it('should reset More aria-expanded after outside click', async () => {
      const button = getElement<HTMLButtonElement>('.more-menu-button');
      await click('.more-menu-button');
      expect(button.getAttribute('aria-expanded')).toBe('true');
      await clickOutside();
      expect(button.getAttribute('aria-expanded')).toBe('false');
    });

    it('should reset mobile aria-expanded after outside click', async () => {
      const button = getElement<HTMLButtonElement>('.mobile-menu-button');
      await click('.mobile-menu-button');
      expect(button.getAttribute('aria-expanded')).toBe('true');
      await clickOutside();
      expect(button.getAttribute('aria-expanded')).toBe('false');
    });

    it('should reopen More after outside-click dismissal', async () => {
      await click('.more-menu-button');
      expect(isMoreMenuHidden()).toBe(false);
      await clickOutside();
      expect(isMoreMenuHidden()).toBe(true);
      await click('.more-menu-button');
      expect(isMoreMenuHidden()).toBe(false);
    });
  });

  // 9. Escape Key and Keyboard Focus Restoration
  describe('Keyboard Focus Restoration', () => {
    async function pressEscape(target: HTMLElement): Promise<KeyboardEvent> {
      const event = new KeyboardEvent('keydown', {
        key: 'Escape',
        bubbles: true,
        cancelable: true
      });
      target.dispatchEvent(event);
      fixture.detectChanges();
      await fixture.whenStable();
      return event;
    }

    it('should close More when Escape is pressed on a dropdown link', async () => {
      await click('.more-menu-button');
      expect(isMoreMenuHidden()).toBe(false);
      await pressEscape(getElement<HTMLAnchorElement>('.dropdown-link'));
      expect(isMoreMenuHidden()).toBe(true);
    });

    it('should restore focus to More button after Escape', async () => {
      await click('.more-menu-button');
      const link = getElement<HTMLAnchorElement>('.dropdown-link');
      const button = getElement<HTMLButtonElement>('.more-menu-button');
      link.focus();
      expect(document.activeElement).toBe(link);
      await pressEscape(link);
      expect(document.activeElement).toBe(button);
      expect(isMoreMenuHidden()).toBe(true);
    });

    it('should close mobile navigation when Escape is pressed on a link', async () => {
      await click('.mobile-menu-button');
      expect(isMobileMenuHidden()).toBe(false);
      await pressEscape(getElement<HTMLAnchorElement>('.mobile-nav-link'));
      expect(isMobileMenuHidden()).toBe(true);
    });

    it('should restore focus to mobile button after Escape', async () => {
      await click('.mobile-menu-button');
      // Unit-test viewport mocks do not necessarily update CSS media queries.
      // Make the mobile controls focusable without changing production styles.
      expect(isMobileMenuHidden()).toBe(false);
      getElement<HTMLElement>('#mobile-navigation').style.setProperty('display', 'block', 'important');
      getElement<HTMLButtonElement>('.mobile-menu-button').style.setProperty('display', 'inline-flex', 'important');
      const link = getElement<HTMLAnchorElement>('.mobile-nav-link');
      const button = getElement<HTMLButtonElement>('.mobile-menu-button');
      link.focus();
      expect(document.activeElement).toBe(link);
      await pressEscape(link);
      expect(document.activeElement).toBe(button);
      expect(isMobileMenuHidden()).toBe(true);
    });

    it('should preserve focus when both menus are closed', async () => {
      const brand = getElement<HTMLAnchorElement>('.navbar-brand');
      brand.focus();
      expect(document.activeElement).toBe(brand);
      await pressEscape(brand);
      expect(document.activeElement).toBe(brand);
      expect(isMoreMenuHidden()).toBe(true);
      expect(isMobileMenuHidden()).toBe(true);
    });

    it('should prevent default Escape behavior when More is open', async () => {
      await click('.more-menu-button');
      const event = await pressEscape(getElement<HTMLButtonElement>('.more-menu-button'));
      expect(event.defaultPrevented).toBe(true);
    });

    it('should prevent default Escape behavior when mobile navigation is open', async () => {
      await click('.mobile-menu-button');
      const event = await pressEscape(getElement<HTMLButtonElement>('.mobile-menu-button'));
      expect(event.defaultPrevented).toBe(true);
    });

    it('should not prevent default Escape behavior when both menus are closed', async () => {
      const event = await pressEscape(getElement<HTMLAnchorElement>('.navbar-brand'));
      expect(event.defaultPrevented).toBe(false);
    });
  });


  describe('More route activity', () => {
    it('should activate More for Education', async () => {
      await navigate('/education');
      expect(getElement('.more-menu').classList.contains('more-route-active')).toBe(true);
      expect(getElement('.more-menu-button').classList.contains('active')).toBe(true);
      expect(isMoreMenuHidden()).toBe(true);
    });
    it('should activate More for Certifications', async () => {
      await navigate('/certifications');
      expect(getElement('.more-menu').classList.contains('more-route-active')).toBe(true);
      expect(getElement('.more-menu-button').classList.contains('active')).toBe(true);
      expect(isMoreMenuHidden()).toBe(true);
    });
    it('should activate More for Achievements', async () => {
      await navigate('/achievements');
      expect(getElement('.more-menu').classList.contains('more-route-active')).toBe(true);
      expect(getElement('.more-menu-button').classList.contains('active')).toBe(true);
      expect(isMoreMenuHidden()).toBe(true);
    });
    it('should activate More for Blog', async () => {
      await navigate('/blog');
      expect(getElement('.more-menu').classList.contains('more-route-active')).toBe(true);
      expect(getElement('.more-menu-button').classList.contains('active')).toBe(true);
      expect(isMoreMenuHidden()).toBe(true);
    });
    it('should activate More for Resume', async () => {
      await navigate('/resume');
      expect(getElement('.more-menu').classList.contains('more-route-active')).toBe(true);
      expect(getElement('.more-menu-button').classList.contains('active')).toBe(true);
      expect(isMoreMenuHidden()).toBe(true);
    });
    it('should activate More for a blog detail route', async () => {
      await navigate('/blog/spring-boot');
      expect(getElement('.more-menu-button').classList.contains('active')).toBe(true);
    });
    it('should clear More activity after navigating to a primary route', async () => {
      await navigate('/education');
      await navigate('/about');
      expect(getElement('.more-menu-button').classList.contains('active')).toBe(false);
    });
    it('should keep More active after opening and closing the dropdown', async () => {
      await navigate('/resume');
      await click('.more-menu-button');
      await click('.more-menu-button');
      expect(getElement('.more-menu-button').classList.contains('active')).toBe(true);
      expect(isMoreMenuHidden()).toBe(true);
    });
    it('should not mark the More button itself as the current page', async () => {
      await navigate('/education');
      expect(getElement('.more-menu-button').hasAttribute('aria-current')).toBe(false);
      expect(getElement('.dropdown-link[href="/education"]').getAttribute('aria-current')).toBe('page');
    });
  });

  describe('Responsive menu management', () => {
    async function resize(width: number): Promise<void> {
      Object.defineProperty(window, 'innerWidth', { configurable: true, value: width });
      window.dispatchEvent(new Event('resize'));
      fixture.detectChanges();
      await fixture.whenStable();
    }
    let originalWidth: PropertyDescriptor | undefined;
    beforeEach(() => { originalWidth = Object.getOwnPropertyDescriptor(window, 'innerWidth'); });
    afterEach(() => {
      if (originalWidth) Object.defineProperty(window, 'innerWidth', originalWidth);
      else Reflect.deleteProperty(window, 'innerWidth');
    });
    it('should close More when crossing into mobile layout', async () => {
      await resize(1280);
      await click('.more-menu-button');
      await resize(1023);
      expect(isMoreMenuHidden()).toBe(true);
    });
    it('should close mobile navigation when crossing into desktop layout', async () => {
      await resize(390);
      await click('.mobile-menu-button');
      await resize(1024);
      expect(isMobileMenuHidden()).toBe(true);
    });
    it('should preserve mobile menu on resize within mobile layout', async () => {
      await resize(390);
      await click('.mobile-menu-button');
      await resize(768);
      expect(isMobileMenuHidden()).toBe(false);
    });
    it('should preserve More on resize within desktop layout', async () => {
      await resize(1280);
      await click('.more-menu-button');
      await resize(1440);
      expect(isMoreMenuHidden()).toBe(false);
    });
    it('should restore focus to brand when focused mobile navigation disappears', async () => {
      await resize(390);
      await click('.mobile-menu-button');
      // Unit-test viewport mocks do not necessarily update CSS media queries.
      // Make the mobile controls focusable without changing production styles.
      expect(isMobileMenuHidden()).toBe(false);
      getElement<HTMLElement>('#mobile-navigation').style.setProperty('display', 'block', 'important');
      getElement<HTMLButtonElement>('.mobile-menu-button').style.setProperty('display', 'inline-flex', 'important');
      const link = getElement<HTMLAnchorElement>('.mobile-nav-link');
      link.focus();
      expect(document.activeElement).toBe(link);
      await resize(1280);
      expect(document.activeElement).toBe(getElement('.navbar-brand'));
    });
  });

  describe('Additional accessibility', () => {
    it('should connect each menu button to its controlled element', () => {
      for (const selector of ['.more-menu-button', '.mobile-menu-button']) {
        const id = getElement(selector).getAttribute('aria-controls');
        expect(id).toBeTruthy();
        expect(element.querySelector('#' + id)).not.toBeNull();
      }
    });
    it('should preserve focus on an outside control when dismissing More', async () => {
      const outside = document.createElement('button');
      document.body.appendChild(outside);
      try {
        await click('.more-menu-button');
        outside.focus();
        outside.click();
        fixture.detectChanges();
        await fixture.whenStable();
        expect(isMoreMenuHidden()).toBe(true);
        expect(document.activeElement).toBe(outside);
      } finally { outside.remove(); }
    });
  });

});
