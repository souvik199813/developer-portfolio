import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Card } from './card';
describe('Card', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [Card], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(Card);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('applies elevated style', async () => { const f=await render(); f.componentRef.setInput('elevated',true); f.detectChanges(); expect(f.nativeElement.querySelector('.elevated')).toBeTruthy(); });
});
