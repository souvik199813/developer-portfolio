import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ProjectCard } from './project-card';
describe('ProjectCard', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [ProjectCard], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(ProjectCard);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('omits unavailable details link', async () => { const f=await render(); expect(f.nativeElement.querySelector('a')).toBeNull(); });
});
