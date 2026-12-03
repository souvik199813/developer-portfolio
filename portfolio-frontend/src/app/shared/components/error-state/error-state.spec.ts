import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ErrorState } from './error-state';
describe('ErrorState', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [ErrorState], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(ErrorState);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('emits action', async () => { const f=await render(); f.componentRef.setInput('actionLabel','Try again'); f.detectChanges(); let count=0; f.componentInstance.retry.subscribe(()=>count++); f.nativeElement.querySelector('button').click(); expect(count).toBe(1); });
});
