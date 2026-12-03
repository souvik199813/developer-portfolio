import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { LoadingSpinner } from './loading-spinner';
describe('LoadingSpinner', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [LoadingSpinner], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(LoadingSpinner);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('exposes status', async () => { const f=await render(); expect(f.nativeElement.querySelector('[role=status]').textContent).toContain('Loading'); });
});
