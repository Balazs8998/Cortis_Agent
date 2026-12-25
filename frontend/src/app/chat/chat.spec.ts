import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { of, Subject } from 'rxjs';
import { Chat } from './chat';
import { ChatResponse, OllamaChatService } from '../service/ollama-chat.service';

describe('Chat workspace', () => {
  const id = '12345678-1234-4234-8234-123456789abc';
  let response: Subject<Partial<ChatResponse>>;
  let fixture: ComponentFixture<Chat>;
  let component: Chat;
  let calls: unknown[];
  beforeEach(() => {
    response = new Subject();
    calls = [];
    TestBed.configureTestingModule({
      imports: [Chat],
      providers: [
        provideRouter([]),
        {
          provide: ActivatedRoute,
          useValue: { paramMap: of(convertToParamMap({ conversationId: id })) },
        },
        {
          provide: OllamaChatService,
          useValue: {
            sendMessage: (request: unknown) => {
              calls.push(request);
              return response;
            },
          },
        },
      ],
    });
    fixture = TestBed.createComponent(Chat);
    component = fixture.componentInstance;
  });
  it('allows native pointer actions on chat controls and only raises floating panels', () => {
    fixture.detectChanges();
    const root: HTMLElement = fixture.nativeElement;
    for (const mode of ['split', 'chat', 'float'] as const) {
      component.show(mode);
      fixture.detectChanges();
      const controls = root.querySelectorAll('.profile-fields select, .composer textarea');
      expect(controls.length).toBe(4);
      const layer = component.chatPanel.layer();
      for (const control of controls) {
        const event = new PointerEvent('pointerdown', { bubbles: true, cancelable: true });
        control.dispatchEvent(event);
        expect(event.defaultPrevented).toBe(false);
      }
      if (mode === 'float') expect(component.chatPanel.layer()).toBeGreaterThan(layer);
      else expect(component.chatPanel.layer()).toBe(layer);
    }
  });
  it('sends the existing API contract and records the real response', () => {
    component.draft.set('  24 + 18  ');
    component.sendMessage();
    component.sendMessage();
    expect(calls).toEqual([
      {
        conversationId: id,
        message: '24 + 18',
        provider: 'OLLAMA',
        model: 'qwen3.5:4b',
        think: true,
      },
    ]);
    expect(component.selected()?.status).toBe('Running');
    response.next({ message: '42' });
    response.complete();
    expect(component.messages().at(-1)?.content).toBe('42');
    expect(component.selected()?.response).toEqual({ message: '42' });
    expect(component.selected()?.status).toBe('Completed');
    expect(component.isLoading()).toBe(false);
  });
  it('keeps failed attempts visible and restores the draft', () => {
    component.draft.set('hello');
    component.sendMessage();
    response.error({ status: 500, error: 'failed' });
    expect(component.selected()?.status).toBe('Failed');
    expect(component.messages()[0].failed).toBe(true);
    expect(component.draft()).toBe('hello');
    expect(component.isLoading()).toBe(false);
  });
  it('sends normal GPT-OSS as boolean false and preserves each request profile', () => {
    component.model.set('gpt-oss:20b');
    component.think.set(false);
    component.draft.set('hello');
    component.sendMessage();
    expect(calls[0]).toEqual({
      conversationId: id,
      message: 'hello',
      provider: 'OLLAMA',
      model: 'gpt-oss:20b',
      think: false,
    });
    component.model.set('qwen3:8b');
    component.think.set(true);
    expect(component.selected()?.request).toEqual({
      conversationId: id,
      message: 'hello',
      provider: 'OLLAMA',
      model: 'gpt-oss:20b',
      think: false,
    });
  });
  it('renders selected response issues and done reason without using the latest request', () => {
    component.draft.set('first');
    component.sendMessage();
    const firstId = component.selectedId();
    response.next({
      message: 'Partial answer',
      agentTerminationReason: 'COMPLETED',
      agentResponseIssues: ['MODEL_OUTPUT_TRUNCATED'],
      llmTelemetry: { complete: true, calls: [{ kind: 'INITIAL', doneReason: 'length' }] },
    });
    response.complete();
    expect(component.selected()?.status).toBe('Warning');
    expect(component.messages().at(-1)?.issues).toEqual(['MODEL_OUTPUT_TRUNCATED']);
    response = new Subject();
    component.draft.set('second');
    component.sendMessage();
    response.error({ status: 500, error: 'latest failure' });
    component.selectedId.set(firstId);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Csonkolt válasz');
    expect(fixture.nativeElement.textContent).toContain('length');
    expect(fixture.nativeElement.querySelector('.inspector-content').textContent).not.toContain(
      'latest failure',
    );
    expect(component.selectedIssues()).toEqual(['MODEL_OUTPUT_TRUNCATED']);
  });
  it('displays empty and unknown issues and deduplicates truncation warnings', () => {
    component.draft.set('hello');
    component.sendMessage();
    response.next({
      message: '',
      agentTerminationReason: 'COMPLETED',
      llmTelemetry: { complete: true, calls: [{ kind: 'INITIAL', doneReason: 'length' }] },
      agentResponseIssues: ['MODEL_OUTPUT_TRUNCATED', 'FUTURE_ISSUE'],
    });
    response.complete();
    fixture.detectChanges();
    expect(component.selectedIssues()).toEqual([
      'MODEL_OUTPUT_TRUNCATED',
      'FUTURE_ISSUE',
      'MODEL_RESPONSE_EMPTY',
    ]);
    expect(fixture.nativeElement.textContent).toContain('Üres válasz');
    expect(fixture.nativeElement.textContent).toContain('FUTURE_ISSUE');
  });
  it('switches providers without losing local settings or rewriting history', async () => {
    component.model.set('qwen3:8b');
    fixture.detectChanges();
    await fixture.whenStable();
    const provider = fixture.nativeElement.querySelector(
      '[aria-label="Provider"]',
    ) as HTMLSelectElement;
    const model = fixture.nativeElement.querySelector('[aria-label="Modell"]') as HTMLSelectElement;
    const mode = fixture.nativeElement.querySelector(
      '[aria-label="Működési profil"]',
    ) as HTMLSelectElement;
    expect(Array.from(model.options, (o) => o.value)).toEqual([
      'qwen3.5:4b',
      'qwen3:8b',
      'gpt-oss:20b',
    ]);
    provider.value = 'OPENAI';
    provider.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    await fixture.whenStable();
    expect(Array.from(model.options, (o) => o.value)).toEqual(['gpt-6-luna']);
    expect(model.value).toBe('gpt-6-luna');
    expect(mode.disabled).toBe(true);
    component.draft.set('Szia!');
    component.sendMessage();
    expect(calls).toEqual([
      {
        conversationId: id,
        message: 'Szia!',
        provider: 'OPENAI',
        model: 'gpt-6-luna',
        think: false,
      },
    ]);
    expect(component.selected()?.request).toEqual(calls[0]);
    response.next({
      message: 'Hello',
      llmTelemetry: { complete: false, calls: [{ kind: 'INITIAL', provider: 'OLLAMA' }] },
    });
    response.complete();
    provider.value = 'OLLAMA';
    provider.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    await fixture.whenStable();
    expect(mode.disabled).toBe(false);
    expect(model.value).toBe('qwen3:8b');
    expect(component.profile().think).toBe(true);
    expect(component.selected()?.request.provider).toBe('OPENAI');
    expect(component.reportedProviders()).toBe('OLLAMA');
    expect(fixture.nativeElement.textContent).toContain('eltérő providert');
  });
  it('protects a new draft when the previous request fails', () => {
    component.draft.set('first');
    component.sendMessage();
    component.draft.set('second');
    response.error({ status: 500 });
    expect(component.draft()).toBe('second');
  });
  it('does not send unsupported tool history to the text-only adapter', () => {
    component.draft.set('hello');
    component.sendMessage();
    response.next({ message: '42', toolCalls: 1 });
    response.complete();
    component.provider.set('OPENAI');
    component.draft.set('hello again');
    component.sendMessage();
    expect(calls.length).toBe(1);
    expect(component.draft()).toBe('hello again');
    component.provider.set('OLLAMA');
    expect(component.incompatibleHistory()).toBe(false);
  });
  it('keeps state across views, clamps split, and preserves a long draft', () => {
    component.draft.set('a'.repeat(10001));
    component.tab.set('Timeline');
    component.show('inspect');
    component.show('split');
    for (let i = 0; i < 30; i++)
      component.resizeKey(new KeyboardEvent('keydown', { key: 'ArrowRight' }));
    expect(component.split()).toBe(64);
    expect(component.tab()).toBe('Timeline');
    component.sendMessage();
    expect(calls).toEqual([]);
    expect(component.draft().length).toBe(10001);
    component.draft.set('a'.repeat(10000));
    component.sendMessage();
    expect(calls.length).toBe(1);
  });
  it('submits only plain Enter, keeping newlines and IME input intact', () => {
    component.draft.set('text');
    for (const options of [{ shiftKey: true }, { isComposing: true }, { repeat: true }]) {
      component.onInputKeydown(new KeyboardEvent('keydown', { key: 'Enter', ...options }));
    }
    expect(calls.length).toBe(0);
    component.onInputKeydown(new KeyboardEvent('keydown', { key: 'Enter' }));
    expect(calls.length).toBe(1);
  });
  it('binds model and mode selectors and disables them during a request', async () => {
    fixture.detectChanges();
    await fixture.whenStable();
    const model = fixture.nativeElement.querySelector('[aria-label="Modell"]') as HTMLSelectElement;
    model.value = model.options[2].value;
    model.dispatchEvent(new Event('change'));
    const mode = fixture.nativeElement.querySelector(
      '[aria-label="Működési profil"]',
    ) as HTMLSelectElement;
    mode.value = mode.options[1].value;
    mode.dispatchEvent(new Event('change'));
    fixture.detectChanges();
    expect(component.model()).toBe('gpt-oss:20b');
    expect(component.think()).toBe(false);
    expect(fixture.nativeElement.textContent).toContain('low gondolkodási szint');
    component.draft.set('test');
    component.sendMessage();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('fieldset').disabled).toBe(true);
    response.complete();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('fieldset').disabled).toBe(false);
  });
  it('marks limit termination as a warning even with a nonempty answer', () => {
    component.draft.set('hello');
    component.sendMessage();
    response.next({ message: 'Partial result', agentTerminationReason: 'TOOL_LIMIT_REACHED' });
    expect(component.selected()?.status).toBe('Warning');
  });
  it('does not submit whitespace', () => {
    component.draft.set('   ');
    component.sendMessage();
    expect(calls.length).toBe(0);
  });
  it('uses only the final call for the response warning and sums both attempts', () => {
    component.draft.set('hello');
    component.sendMessage();
    response.next({
      message: 'Hi',
      llmTelemetry: {
        complete: true,
        calls: [
          { kind: 'INITIAL', doneReason: 'length', inputTokens: 400, outputTokens: 0 },
          {
            kind: 'RETRY',
            doneReason: 'stop',
            inputTokens: 600,
            outputTokens: 35,
            generationDurationMs: 700,
          },
        ],
      },
    });
    component.tab.set('LLM Usage');
    fixture.detectChanges();
    const inspector = fixture.nativeElement.querySelector('.inspector-content');
    expect(component.selectedIssues()).toEqual([]);
    expect(component.finalDoneReason(component.selected()?.response)).toBe('stop');
    expect(inspector.textContent).toContain('Full execution');
    expect(inspector.textContent).toContain('1,035');
  });
  it('shows the selected run call details and preserves the HTTP timeline', () => {
    component.draft.set('hello');
    component.sendMessage();
    response.next({
      message: 'Hi',
      llmTelemetry: {
        complete: true,
        calls: [
          {
            kind: 'INITIAL',
            status: 'EMPTY_RESPONSE',
            inputTokens: 100,
            outputTokens: 0,
            durationMs: 500,
          },
          {
            kind: 'RETRY',
            status: 'SUCCESS',
            inputTokens: 125,
            outputTokens: 20,
            durationMs: 600,
            doneReason: 'stop',
          },
        ],
      },
    });
    component.tab.set('Timeline');
    fixture.detectChanges();
    const inspector = fixture.nativeElement.querySelector('.inspector-content');
    expect(inspector.querySelector('.call-details').textContent.replace(/\s+/g, ' ')).toContain(
      'Retry · Call 2',
    );
    expect(inspector.textContent).toContain('HTTP REQUEST HISTORY');
    const first = inspector.querySelector('.call-node') as HTMLButtonElement;
    first.click();
    fixture.detectChanges();
    expect(inspector.querySelector('.call-details').textContent.replace(/\s+/g, ' ')).toContain(
      'Initial request · Call 1',
    );
    expect(inspector.querySelector('.call-details').textContent).toContain('100');
  });
});
