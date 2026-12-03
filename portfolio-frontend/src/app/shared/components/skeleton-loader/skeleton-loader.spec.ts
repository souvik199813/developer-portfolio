import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SkeletonLoader } from './skeleton-loader';
describe('SkeletonLoader', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [SkeletonLoader], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(SkeletonLoader);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('renders requested rows', async () => { const f=await render(); f.componentRef.setInput('rows',5); f.detectChanges(); expect(f.nativeElement.querySelectorAll('.line').length).toBe(5); });
});
