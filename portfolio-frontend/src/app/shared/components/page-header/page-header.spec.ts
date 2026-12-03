import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { PageHeader } from './page-header';
describe('PageHeader', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [PageHeader], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(PageHeader);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('renders the heading', async () => { const f=await render(); f.componentRef.setInput('title','Example'); f.detectChanges(); expect(f.nativeElement.querySelector('h1').textContent).toBe('Example'); });
});
