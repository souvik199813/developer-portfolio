import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { EmptyState } from './empty-state';
describe('EmptyState', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [EmptyState], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(EmptyState);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('emits action', async () => { const f=await render(); f.componentRef.setInput('actionLabel','Try again'); f.detectChanges(); let count=0; f.componentInstance.action.subscribe(()=>count++); f.nativeElement.querySelector('button').click(); expect(count).toBe(1); });
});
