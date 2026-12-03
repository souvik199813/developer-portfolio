import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Timeline } from './timeline';
describe('Timeline', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [Timeline], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(Timeline);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('renders entries', async () => { const f=await render(); f.componentRef.setInput('items',[{id:'1',title:'Developer',organization:'Company',period:'2026',description:'Work'}]); f.detectChanges(); expect(f.nativeElement.querySelectorAll('li').length).toBe(1); });
});
