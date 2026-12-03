import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Projects } from './projects';
import { PROJECTS } from '../../core/constants/portfolio-content.constants';

describe('Projects', () => {
  let fixture: ComponentFixture<Projects>;
  let component: Projects;
  let element: HTMLElement;
  beforeEach(async () => {
    await TestBed.configureTestingModule({ imports: [Projects], providers: [provideRouter([])] }).compileComponents();
    fixture = TestBed.createComponent(Projects); component = fixture.componentInstance; element = fixture.nativeElement; fixture.detectChanges(); await fixture.whenStable();
  });
  it('creates', () => expect(component).toBeTruthy());
  it('shows all projects by default', () => expect(component.filteredProjects()).toEqual(PROJECTS));
  it('filters case-insensitively by title', () => { component.query.set('BESCOM'); expect(component.filteredProjects().map(item => item.id)).toEqual(['bescom-gst']); });
  it('filters by technology', () => { component.query.set('InsureMO'); expect(component.filteredProjects().map(item => item.id)).toEqual(['claim-management']); });
  it('filters by domain', () => { component.category.set('Insurance'); expect(component.filteredProjects().map(item => item.id)).toEqual(['claim-management']); });
  it('combines filters', () => { component.category.set('Insurance'); component.query.set('Angular'); expect(component.filteredProjects()).toEqual([]); });
  it('clears both filters', () => { component.category.set('Insurance'); component.query.set('unknown'); component.resetFilters(); expect(component.filteredProjects()).toEqual(PROJECTS); });
  it('renders an empty state when there are no results', async () => { component.query.set('no-such-project'); fixture.detectChanges(); await fixture.whenStable(); expect(element.querySelector('app-empty-state')).not.toBeNull(); });
  it('responds to the search input', async () => { const input = element.querySelector<HTMLInputElement>('#project-search')!; input.value = 'BESCOM'; input.dispatchEvent(new Event('input', { bubbles: true })); fixture.detectChanges(); await fixture.whenStable(); expect(element.querySelectorAll('app-project-card').length).toBe(1); });
});
