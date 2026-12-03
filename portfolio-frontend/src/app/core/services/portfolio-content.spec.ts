import { TestBed } from '@angular/core/testing';
import { firstValueFrom } from 'rxjs';
import { PortfolioContentService } from './portfolio-content';
import { PROJECTS, BLOG_ARTICLES } from '../constants/portfolio-content.constants';

describe('PortfolioContentService', () => {
  let service: PortfolioContentService;
  beforeEach(() => { TestBed.configureTestingModule({}); service = TestBed.inject(PortfolioContentService); });
  it('creates', () => expect(service).toBeTruthy());
  it('provides professional summary', async () => expect(await firstValueFrom(service.getSummary())).toContain('3+ years'));
  it('provides language data', async () => expect(await firstValueFrom(service.getLanguages())).toContain('Bengali'));
  it('provides unique skill groups', async () => { const items = await firstValueFrom(service.getSkills()); expect(items.length).toBeGreaterThan(0); expect(new Set(items.map(item => item.name)).size).toBe(items.length); });
  it('provides career history with confirmed end date', async () => { const items = await firstValueFrom(service.getExperience()); expect(items[0].period).toContain('Nov 2026'); });
  it('provides projects with unique IDs', async () => { const items = await firstValueFrom(service.getProjects()); expect(items).toEqual(PROJECTS); expect(new Set(items.map(item => item.id)).size).toBe(items.length); });
  it('returns only featured projects', async () => { const items = await firstValueFrom(service.getFeaturedProjects()); expect(items.length).toBeGreaterThan(0); expect(items.every(item => item.featured)).toBe(true); });
  it('finds a project by ID', async () => expect((await firstValueFrom(service.getProject('bescom-gst')))?.id).toBe('bescom-gst'));
  it('returns null for unknown projects', async () => expect(await firstValueFrom(service.getProject('unknown'))).toBeNull());
  it('provides education', async () => expect((await firstValueFrom(service.getEducation())).length).toBe(2));
  it('provides certification data', async () => expect((await firstValueFrom(service.getCertifications())).length).toBe(2));
  it('provides achievements', async () => expect((await firstValueFrom(service.getAchievements())).length).toBeGreaterThan(0));
  it('provides articles with unique IDs', async () => { const items = await firstValueFrom(service.getArticles()); expect(items).toEqual(BLOG_ARTICLES); expect(new Set(items.map(item => item.id)).size).toBe(items.length); });
  it('finds an article by ID', async () => expect((await firstValueFrom(service.getArticle('angular-reusable-components')))?.category).toBe('Angular'));
  it('returns null for unknown articles', async () => expect(await firstValueFrom(service.getArticle('unknown'))).toBeNull());
  it('provides the portfolio repository URL', async () => expect(await firstValueFrom(service.getRepositoryUrl())).toBe('https://github.com/souvik199813/developer-portfolio'));
});
