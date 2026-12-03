import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { StatCard } from './stat-card';
describe('StatCard', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [StatCard], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(StatCard);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('renders numeric value', async () => { const f=await render(); f.componentRef.setInput('value',3); f.detectChanges(); expect(f.nativeElement.querySelector('strong').textContent).toBe('3'); });
});
