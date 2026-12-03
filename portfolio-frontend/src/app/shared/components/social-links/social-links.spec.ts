import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { SocialLinks } from './social-links';
describe('SocialLinks', () => {
  async function render() {
    await TestBed.configureTestingModule({ imports: [SocialLinks], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(SocialLinks);
    fixture.detectChanges(); await fixture.whenStable(); return fixture;
  }
  it('creates the component', async () => { const f = await render(); expect(f.componentInstance).toBeTruthy(); });
  it('renders safe links only', async () => { const f=await render(); f.componentRef.setInput('links',[{id:'1',label:'GitHub',url:'https://github.com',external:true},{id:'2',label:'Bad',url:'javascript:alert(1)',external:false}]); f.detectChanges(); expect(f.nativeElement.querySelectorAll('a').length).toBe(1); expect(f.nativeElement.querySelector('a').rel).toBe('noopener noreferrer'); });
});
