import { Injectable } from '@angular/core';
import { of, type Observable } from 'rxjs';
import type { SkillItem, TimelineItem } from '../../shared/models/ui.model';
import type { PortfolioProject, EducationItem, CertificationItem, AchievementItem, BlogArticle } from '../models/portfolio-content.model';
import { PROFESSIONAL_SUMMARY, LANGUAGES, SKILLS, EXPERIENCE, PROJECTS, EDUCATION, CERTIFICATIONS, ACHIEVEMENTS, BLOG_ARTICLES, PORTFOLIO_REPOSITORY_URL } from '../constants/portfolio-content.constants';

@Injectable({ providedIn: 'root' })
export class PortfolioContentService {
  getSummary(): Observable<string> { return of(PROFESSIONAL_SUMMARY); }
  getLanguages(): Observable<readonly string[]> { return of(LANGUAGES); }
  getSkills(): Observable<readonly SkillItem[]> { return of(SKILLS); }
  getExperience(): Observable<readonly TimelineItem[]> { return of(EXPERIENCE); }
  getProjects(): Observable<readonly PortfolioProject[]> { return of(PROJECTS); }
  getFeaturedProjects(): Observable<readonly PortfolioProject[]> { return of(PROJECTS.filter(project => project.featured)); }
  getProject(id: string): Observable<PortfolioProject | null> { return of(PROJECTS.find(project => project.id === id) ?? null); }
  getEducation(): Observable<readonly EducationItem[]> { return of(EDUCATION); }
  getCertifications(): Observable<readonly CertificationItem[]> { return of(CERTIFICATIONS); }
  getAchievements(): Observable<readonly AchievementItem[]> { return of(ACHIEVEMENTS); }
  getArticles(): Observable<readonly BlogArticle[]> { return of(BLOG_ARTICLES); }
  getArticle(id: string): Observable<BlogArticle | null> { return of(BLOG_ARTICLES.find(article => article.id === id) ?? null); }
  getRepositoryUrl(): Observable<string> { return of(PORTFOLIO_REPOSITORY_URL); }
}
