import { ChangeDetectionStrategy, Component, computed, input } from '@angular/core';

@Component({
  selector: 'app-admin-markdown',
  template: `@for (block of blocks(); track $index) {
    @switch (block.kind) {
      @case ('code') { <pre><code>{{ block.text }}</code></pre> }
      @case ('heading') { <h3>{{ block.text }}</h3> }
      @case ('list') { <ul>@for (line of block.text.split('\x5cn'); track $index) { <li>{{ line }}</li> }</ul> }
      @default { <p>{{ block.text }}</p> }
    }
  }`,
  styles: [`:host { display: grid; gap: 0.75rem; overflow-wrap: anywhere; }
    h3 { font-size: 1.2rem; } ul { padding-inline-start: 1.25rem; list-style: disc; }
    pre { overflow: auto; padding: .75rem; background: var(--bg-tertiary); border-radius: .5rem; }`],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class AdminMarkdown {
  readonly source = input.required<string>();
  protected readonly blocks = computed(() => this.source().split(/^(?:\x60{3})[^\n]*\n?/m).flatMap((section, index) => {
    if (index % 2) return [{ kind: 'code', text: section.replace(/\n$/, '') }];
    return section.trim().split(/\n\s*\n/).filter(Boolean).flatMap(block => {
      const heading = /^(#{1,6}) +(.+)(?:\n|$)/.exec(block);
      if (heading) {
        const rest = block.slice(heading[0].length).trim();
        return rest ? [{ kind: 'heading', text: heading[2] }, { kind: 'paragraph', text: rest }] : [{ kind: 'heading', text: heading[2] }];
      }
      if (block.split('\n').every(line => /^[-*] /.test(line))) {
        return [{ kind: 'list', text: block.replace(/^[-*] /gm, '') }];
      }
      return [{ kind: 'paragraph', text: block }];
    });
  }));
}
