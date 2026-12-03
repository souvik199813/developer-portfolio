import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { BackToTop } from './back-to-top';
describe('BackToTop', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [BackToTop], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(BackToTop);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('is hidden initially', async () => { const f=await render(); expect(f.nativeElement.querySelector('button')).toBeNull(); });
  it('shows at threshold zero', async () => { const f=await render(); f.componentRef.setInput('threshold',0); f.detectChanges(); expect(f.nativeElement.querySelector('button')).toBeTruthy(); });
});
