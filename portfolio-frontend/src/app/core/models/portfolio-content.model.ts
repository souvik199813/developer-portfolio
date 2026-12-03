import type { ProjectItem } from '../../shared/models/ui.model';

export type ProjectCategory = 'GST compliance' | 'Product authentication' | 'Insurance';
export interface PortfolioProject extends ProjectItem {
  readonly category: ProjectCategory;
  readonly overview: string;
  readonly contributions: readonly string[];
  readonly featured: boolean;
}
export interface EducationItem {
  readonly id: string; readonly qualification: string; readonly institution: string;
  readonly location: string; readonly period: string;
}
export interface CertificationItem {
  readonly id: string; readonly title: string; readonly issuer: string; readonly date: string;
}
export interface AchievementItem {
  readonly id: string; readonly title: string; readonly description: string;
}
export interface BlogArticle {
  readonly id: string; readonly title: string; readonly category: string;
  readonly summary: string; readonly sections: readonly {readonly heading: string; readonly body: string}[];
  readonly code?: string;
}
