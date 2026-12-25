import { TestBed } from '@angular/core/testing';
import { AssistantText, splitReply } from './assistant-text';

describe('Assistant text', () => {
  it('keeps fenced code separate and shows an unfinished block as plain text', () => {
    expect(splitReply('Példa\n```java\n  int x = 1;\n```\nVége')).toEqual([
      { text: 'Példa' },
      { language: 'java', text: '  int x = 1;' },
      { text: 'Vége' },
    ]);
    expect(splitReply('```java\nint x')).toEqual([{ text: '```java\nint x' }]);
  });
  it('renders markup as text in code and prose', () => {
    const fixture = TestBed.createComponent(AssistantText);
    fixture.componentRef.setInput('text', '<b>hello</b>\n```html\n<button>ok</button>\n```');
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('button,b')).toBeNull();
    expect(fixture.nativeElement.querySelector('code').textContent).toBe('<button>ok</button>');
  });
});
