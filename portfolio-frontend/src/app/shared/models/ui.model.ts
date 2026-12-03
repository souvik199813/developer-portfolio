export type ButtonVariant = 'primary' | 'secondary' | 'outline' | 'ghost';
export type UiSize = 'sm' | 'md' | 'lg';
export type BadgeTone = 'neutral' | 'success' | 'warning' | 'error';
export interface SkillItem { readonly name: string; readonly category: string; readonly technologies: readonly string[]; }
export interface ProjectItem { readonly id: string; readonly title: string; readonly description: string; readonly technologies: readonly string[]; }
export interface TimelineItem { readonly id: string; readonly title: string; readonly organization: string; readonly period: string; readonly description: string; }
