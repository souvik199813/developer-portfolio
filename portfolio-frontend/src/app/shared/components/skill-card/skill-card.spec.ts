import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SkillCard } from './skill-card';
describe('SkillCard', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [SkillCard], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(SkillCard);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('renders technologies', async () => { const f=await render(); f.componentRef.setInput('skill',{name:'Backend',category:'Java',technologies:['Spring']}); f.detectChanges(); expect(f.nativeElement.textContent).toContain('Spring'); });
});
