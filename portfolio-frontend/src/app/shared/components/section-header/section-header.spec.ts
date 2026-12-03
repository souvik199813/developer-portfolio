import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SectionHeader } from './section-header';
describe('SectionHeader', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [SectionHeader], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(SectionHeader);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('renders the heading', async () => { const f=await render(); f.componentRef.setInput('title','Example'); f.detectChanges(); expect(f.nativeElement.querySelector('h2').textContent).toBe('Example'); });
});
