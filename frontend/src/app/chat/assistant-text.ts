import { Component, computed, input } from '@angular/core';

// Keep the raw response intact for copying and tracing. Never interpret model text as HTML.
export function splitReply(text: string) {
  const blocks: { text: string; language?: string }[] = [];
  const fence = /^```([\w+.#-]*)[ \t]*\r?\n([\s\S]*?)^```[ \t]*\r?$/gm;
  let start = 0;
  for (const match of text.matchAll(fence)) {
    const before = text.slice(start, match.index);
    if (before.trim()) blocks.push({ text: before.trimEnd() });
    blocks.push({ language: match[1] || 'code', text: match[2].replace(/\r?\n$/, '') });
    start = match.index + match[0].length;
  }
  if (start < text.length) blocks.push({ text: text.slice(start).replace(/^\r?\n/, '') });
  return blocks;
}

@Component({
  selector: 'app-assistant-text',
  template: `
    @for (block of blocks(); track $index) {
      @if (block.language) {
        <figure>
          <figcaption>{{ block.language }}</figcaption>
          <pre tabindex="0"><code>{{block.text}}</code></pre>
        </figure>
      } @else {
        <p>{{ block.text }}</p>
      }
    }
  `,
  styles: `
    :host {
      display: block;
    }
    p {
      font-size: 16px;
      line-height: 1.75;
      white-space: pre-wrap;
      overflow-wrap: anywhere;
      margin: 8px 0 0;
    }
    figure {
      margin: 14px 0;
      border: 1px solid var(--line);
      border-radius: 11px;
      background: var(--bg);
    }
    figcaption {
      padding: 8px 16px;
      font: 12px var(--mono);
      color: var(--accent);
      border-bottom: 1px solid var(--line);
      overflow-wrap: anywhere;
    }
    pre {
      padding: 16px;
      overflow: auto;
      margin: 0;
      max-height: 50dvh;
    }
    code {
      color: #cef1ff;
      font: 14px/1.65 var(--mono);
    }
  `,
})
export class AssistantText {
  readonly text = input.required<string>();
  readonly blocks = computed(() => splitReply(this.text()));
}
