import { Component, ChangeDetectionStrategy, signal } from '@angular/core';
import { Button } from '../../shared/components/button/button';
import { SectionHeader } from '../../shared/components/section-header/section-header';
import { PageHeader } from '../../shared/components/page-header/page-header';
import { Card } from '../../shared/components/card/card';
import { Badge } from '../../shared/components/badge/badge';
import { SkillCard } from '../../shared/components/skill-card/skill-card';
import { ProjectCard } from '../../shared/components/project-card/project-card';
import { Timeline } from '../../shared/components/timeline/timeline';
import { StatCard } from '../../shared/components/stat-card/stat-card';
import { LoadingSpinner } from '../../shared/components/loading-spinner/loading-spinner';
import { SkeletonLoader } from '../../shared/components/skeleton-loader/skeleton-loader';
import { EmptyState } from '../../shared/components/empty-state/empty-state';
import { ErrorState } from '../../shared/components/error-state/error-state';
import { BackToTop } from '../../shared/components/back-to-top/back-to-top';
import { SocialLinks } from '../../shared/components/social-links/social-links';
@Component({selector:'app-ui-showcase',standalone:true,imports:[Button,SectionHeader,PageHeader,Card,Badge,SkillCard,ProjectCard,Timeline,StatCard,LoadingSpinner,SkeletonLoader,EmptyState,ErrorState,BackToTop,SocialLinks],templateUrl:'./ui-showcase.html',styleUrl:'./ui-showcase.scss',changeDetection:ChangeDetectionStrategy.OnPush})
export class UiShowcase { readonly clicks=signal(0); }
