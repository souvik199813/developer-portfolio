
import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';

import { PortfolioService } from './portfolio';

import {
  PORTFOLIO_PROFILE,
  SOCIAL_LINKS,
  PORTFOLIO_TECH_STACK
} from '../constants/portfolio.constants';

describe('PortfolioService', () => {

  let service: PortfolioService;

  beforeEach(() => {

    TestBed.configureTestingModule({});

    service = TestBed.inject(PortfolioService);

  });


  // ==========================================
  // 1. Service Creation
  // ==========================================

  it('should be created', () => {

    expect(service).toBeTruthy();

  });


  // ==========================================
  // 2. Portfolio Profile
  // ==========================================

  it('should return the portfolio profile', async () => {

    const profile = await firstValueFrom(
      service.getProfile()
    );

    expect(profile).toEqual(PORTFOLIO_PROFILE);

  });


  it('should return a valid full name', async () => {

    const profile = await firstValueFrom(
      service.getProfile()
    );

    expect(profile.fullName.trim().length)
      .toBeGreaterThan(0);

  });


  it('should return a valid professional title', async () => {

    const profile = await firstValueFrom(
      service.getProfile()
    );

    expect(profile.professionalTitle.trim().length)
      .toBeGreaterThan(0);

  });


  it('should return a valid email address', async () => {

    const profile = await firstValueFrom(
      service.getProfile()
    );

    expect(profile.email)
      .toMatch(/^[^\s@]+@[^\s@]+\.[^\s@]+$/);

  });


  it('should return a valid GitHub URL', async () => {

    const profile = await firstValueFrom(
      service.getProfile()
    );

    const url = new URL(profile.githubUrl);

    expect(url.protocol).toBe('https:');
    expect(url.hostname).toBe('github.com');

  });


  // ==========================================
  // 3. Social Media Links
  // ==========================================

  it('should return configured social links', async () => {

    const links = await firstValueFrom(
      service.getSocialLinks()
    );

    expect(links).toEqual(SOCIAL_LINKS);

  });


  it('should return GitHub as an external link', async () => {

    const links = await firstValueFrom(
      service.getSocialLinks()
    );

    const github = links.find(
      link => link.id === 'github'
    );

    expect(github).toBeDefined();

    expect(github?.external).toBe(true);

    expect(github?.url)
      .toBe(PORTFOLIO_PROFILE.githubUrl);

  });


  it('should return a valid mailto link', async () => {

    const links = await firstValueFrom(
      service.getSocialLinks()
    );

    const email = links.find(
      link => link.id === 'email'
    );

    expect(email).toBeDefined();

    expect(email?.url)
      .toBe(`mailto:${PORTFOLIO_PROFILE.email}`);

    expect(email?.external).toBe(false);

  });


  it('should have unique social link IDs', async () => {

    const links = await firstValueFrom(
      service.getSocialLinks()
    );

    const ids = links.map(link => link.id);

    expect(new Set(ids).size).toBe(ids.length);

  });


  // ==========================================
  // 4. Technology Stack
  // ==========================================

  it('should return the configured technology stack', async () => {

    const technologies = await firstValueFrom(
      service.getTechnologyStack()
    );

    expect(technologies)
      .toEqual(PORTFOLIO_TECH_STACK);

  });


  it('should return a non-empty technology stack', async () => {

    const technologies = await firstValueFrom(
      service.getTechnologyStack()
    );

    expect(technologies.length)
      .toBeGreaterThan(0);

  });


  it('should not contain duplicate technologies', async () => {

    const technologies = await firstValueFrom(
      service.getTechnologyStack()
    );

    expect(new Set(technologies).size)
      .toBe(technologies.length);

  });

});
