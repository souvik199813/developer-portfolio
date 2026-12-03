import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { Button } from './button';
describe('Button', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [Button], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(Button);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('disables while loading', async () => { const f=await render(); f.componentRef.setInput('loading',true); f.detectChanges(); expect(f.nativeElement.querySelector('button').disabled).toBe(true); });
  it('emits on click', async () => { const f=await render(); let count=0; f.componentInstance.pressed.subscribe(()=>count++); f.nativeElement.querySelector('button').click(); expect(count).toBe(1); });
});
