import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Badge } from './badge';
describe('Badge', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [Badge], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(Badge);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('renders label', async () => { const f=await render(); f.componentRef.setInput('label','Java'); f.detectChanges(); expect(f.nativeElement.textContent).toContain('Java'); });
});
