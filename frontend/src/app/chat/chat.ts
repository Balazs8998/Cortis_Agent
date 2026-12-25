import {
  AfterViewInit,
  afterRenderEffect,
  Component,
  DestroyRef,
  ElementRef,
  HostListener,
  ViewChild,
  computed,
  inject,
  signal,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DatePipe, JsonPipe } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize, Subject, takeUntil } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  OllamaChatService,
  isConversationId,
  ChatResponse,
  ChatRequest,
  LlmModel,
  LlmProfile,
  OLLAMA_MODELS,
  OllamaModel,
  LUNA_MODEL,
} from '../service/ollama-chat.service';
import { AssistantText } from './assistant-text';
import { Icon } from '../workspace/icon';
import { Orb } from '../workspace/orb';
import { Panel } from '../workspace/panel';
import { LlmTelemetryPanel } from './telemetry/llm-telemetry-panel';

type Layout = 'chat' | 'split' | 'inspect' | 'float';
interface Message {
  runId: number;
  model?: LlmModel;
  id: number;
  role: 'user' | 'assistant';
  content: string;
  time: number;
  failed?: boolean;
  issues?: string[];
}
interface Run {
  id: number;
  time: number;
  status: 'Running' | 'Completed' | 'Warning' | 'Failed';
  duration: number | null;
  request: ChatRequest;
  response?: ChatResponse;
  remainingToolCalls?: number;
  remainingIterations?: number;
  error?: unknown;
}
@Component({
  selector: 'app-chat',
  imports: [FormsModule, DatePipe, JsonPipe, Panel, LlmTelemetryPanel, Icon, Orb, AssistantText],
  templateUrl: './chat.html',
  styleUrls: [
    './chat.css',
    './inspector.css',
    './profiles.css',
    './conversation.css',
    './overview.css',
  ],
})
export class Chat implements AfterViewInit {
  private service = inject(OllamaChatService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);
  @ViewChild('chatPanel') chatPanel!: Panel;
  @ViewChild('inspectorPanel') inspectorPanel!: Panel;
  @ViewChild('desktop') desktop!: ElementRef<HTMLElement>;
  @ViewChild('messageList') messageList?: ElementRef<HTMLElement>;
  @ViewChild('editor') editor?: ElementRef<HTMLTextAreaElement>;
  @ViewChild('content') inspectorContent?: ElementRef<HTMLElement>;
  readonly conversationId = signal('');
  readonly draft = signal('');
  readonly maxLength = 10000;
  readonly provider = signal<LlmProfile['provider']>('OLLAMA');
  readonly model = signal<OllamaModel>('qwen3.5:4b');
  readonly models = computed(() => (this.provider() === 'OPENAI' ? [LUNA_MODEL] : OLLAMA_MODELS));
  readonly profile = computed<LlmProfile>(() =>
    this.provider() === 'OPENAI'
      ? { provider: 'OPENAI', model: LUNA_MODEL, think: false }
      : { provider: 'OLLAMA', model: this.model(), think: this.think() },
  );
  readonly hasToolHistory = computed(() =>
    this.runs().some(
      (run) => (run.response?.toolCalls ?? 0) > 0 || !!run.response?.toolExecutionResults?.length,
    ),
  );
  readonly incompatibleHistory = computed(
    () => this.provider() === 'OPENAI' && this.hasToolHistory(),
  );
  readonly think = signal(true);
  readonly selectedIssues = computed(() => this.responseIssues(this.selected()?.response));
  readonly isLoading = signal(false);
  readonly errorMessage = signal('');
  readonly messages = signal<Message[]>([]);
  readonly runs = signal<Run[]>([]);
  readonly selectedId = signal<number | null>(null);
  readonly selected = computed(
    () => this.runs().find((r) => r.id === this.selectedId()) ?? this.runs().at(-1),
  );
  readonly reportedProviders = computed(() => {
    const calls = this.selected()?.response?.llmTelemetry?.calls ?? [];
    return [...new Set(calls.map((call) => call.provider).filter(Boolean))].join(', ') || '—';
  });
  readonly selectedToolExecutions = computed(
    () => this.selected()?.response?.toolExecutionResults ?? [],
  );
  readonly tab = signal('Overview');
  readonly runLabel = {
    Running: 'Folyamatban',
    Completed: 'Befejezve',
    Warning: 'Figyelmeztetés',
    Failed: 'Hiba',
  };
  readonly mismatch = computed(() => {
    const run = this.selected();
    return run?.response?.llmTelemetry?.calls?.some(
      (call) => call.provider && call.provider.toUpperCase() !== run.request.provider,
    );
  });
  readonly narrow = signal(window.innerWidth < 900);
  readonly layout = signal<Layout>('split');
  readonly view = computed(() =>
    this.narrow() && this.layout() !== 'inspect' ? 'chat' : this.layout(),
  );
  readonly split = signal(58);
  readonly dragging = signal(false);
  readonly creating = signal(false);
  readonly copied = signal<number | null>(null);
  readonly copyError = signal('');
  private readonly sessionChange = new Subject<void>();
  private copyTimer?: ReturnType<typeof setTimeout>;
  readonly suggestions = [
    {
      icon: 'code',
      label: 'Kódmagyarázat',
      prompt: 'Magyarázd el egy rövid Java-példán, hogyan működik a putIfAbsent()!',
    },
    { icon: 'math', label: 'Számítás', prompt: 'Add össze a 24-et és a 18-at.' },
    {
      icon: 'text',
      label: 'Összefoglalás',
      prompt: 'Foglald össze három pontban a következő szöveget:\n',
    },
  ] as const;
  readonly waveform = [
    1, 2, 2, 1, 3, 5, 3, 2, 4, 9, 13, 7, 5, 11, 18, 12, 6, 9, 19, 26, 16, 8, 11, 21, 15, 7, 4, 9,
    14, 9, 4, 6, 10, 7, 3, 2, 4, 5, 3, 2, 1, 2, 2, 1, 1,
  ];
  readonly tabs = ['Overview', 'Messages', 'LLM Usage', 'Timeline', 'Tools', 'Raw'];
  readonly role = signal('all');
  readonly filteredMessages = computed(() =>
    this.messages().filter((m) => this.role() === 'all' || m.role === this.role()),
  );
  readonly canSend = computed(
    () =>
      !!this.draft().trim() &&
      this.draft().length <= this.maxLength &&
      !!this.conversationId() &&
      !this.isLoading() &&
      !this.creating() &&
      !this.incompatibleHistory(),
  );
  private nextId = 1;
  constructor() {
    this.route.paramMap.pipe(takeUntilDestroyed()).subscribe((params) => {
      const id = params.get('conversationId');
      if (!id || !isConversationId(id)) {
        void this.router.navigate(['/']);
        return;
      }
      if (id === this.conversationId()) return;
      this.sessionChange.next();
      this.conversationId.set(id);
      this.messages.set([]);
      this.runs.set([]);
      this.selectedId.set(null);
      this.tab.set('Overview');
      this.role.set('all');
      this.draft.set('');
      this.errorMessage.set('');
      this.copyError.set('');
      this.copied.set(null);
      this.nextId = 1;
      if (this.view() === 'inspect') this.show('chat');
      this.provider.set('OLLAMA');
    });
    afterRenderEffect(() => {
      this.draft();
      this.resizeEditor();
    });
    this.destroyRef.onDestroy(() => clearTimeout(this.copyTimer));
  }

  newChat() {
    if (this.isLoading() || this.creating()) return;
    if (
      (this.runs().length || this.draft()) &&
      !window.confirm(
        'Új beszélgetés indul. A jelenlegi üzenetek, a piszkozat és az inspector adatai eltűnnek erről a lapról. Folytatod?',
      )
    )
      return;
    this.creating.set(true);
    this.service
      .createConversation()
      .pipe(
        takeUntil(this.sessionChange),
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.creating.set(false)),
      )
      .subscribe({
        next: (id) => void this.router.navigate(['/chat', id]),
        error: () => this.errorMessage.set('Nem sikerült új beszélgetést létrehozni.'),
      });
  }

  show(layout: Layout) {
    if (layout === 'split' && this.view() === 'split') this.split.set(58);
    this.layout.set(layout);
    if (layout === 'float') this.arrange();
  }

  @HostListener('window:resize')
  arrange() {
    this.narrow.set(window.innerWidth < 900);
    if (!this.desktop || this.view() !== 'float') return;
    const { clientWidth: w, clientHeight: h } = this.desktop.nativeElement;
    const left = Math.round((w - 14) * 0.55);
    this.chatPanel.arrange(0, 0, left, h);
    this.inspectorPanel.arrange(left + 14, 0, w - left - 14, h);
  }

  startResize(e: PointerEvent) {
    if (e.button !== 0) return;
    (e.currentTarget as HTMLElement).setPointerCapture(e.pointerId);
    this.dragging.set(true);
  }
  resize(e: PointerEvent) {
    if (!this.dragging()) return;
    const box = this.desktop.nativeElement.getBoundingClientRect();
    this.setSplit((100 * (e.clientX - box.left)) / box.width);
  }
  resizeKey(e: KeyboardEvent) {
    if (e.key !== 'ArrowLeft' && e.key !== 'ArrowRight') return;
    e.preventDefault();
    this.setSplit(this.split() + (e.key === 'ArrowRight' ? 2 : -2));
  }
  private setSplit(value: number) {
    this.split.set(Math.max(36, Math.min(64, Math.round(value))));
  }

  private resizeEditor() {
    const el = this.editor?.nativeElement;
    if (!el || !el.clientWidth) return;
    el.style.height = 'auto';
    el.style.height = el.scrollHeight + 'px';
  }
  ngAfterViewInit() {
    if (!window.ResizeObserver) return;
    let width = 0;
    const observer = new ResizeObserver(([entry]) => {
      if (width !== entry.contentRect.width) {
        width = entry.contentRect.width;
        this.resizeEditor();
      }
    });
    observer.observe(this.editor!.nativeElement);
    this.destroyRef.onDestroy(() => observer.disconnect());
  }
  suggest(prompt: string) {
    const el = this.editor?.nativeElement;
    if (!el) return;
    el.setRangeText(prompt, el.selectionStart, el.selectionEnd, 'end');
    this.draft.set(el.value);
    el.focus();
  }
  inspect(runId: number) {
    this.selectedId.set(runId);
    this.tab.set('Overview');
    if (this.inspectorContent) this.inspectorContent.nativeElement.scrollTop = 0;
    if (this.view() === 'float') this.inspectorPanel.restore();
    else if (this.view() === 'chat') this.show(this.narrow() ? 'inspect' : 'split');
  }
  async copy(content: string, id: number) {
    this.copyError.set('');
    try {
      await navigator.clipboard.writeText(content);
      this.copied.set(id);
      clearTimeout(this.copyTimer);
      this.copyTimer = setTimeout(() => this.copied.set(null), 1600);
    } catch {
      this.copyError.set('A böngésző nem engedte a másolást. Jelöld ki a szöveget kézzel.');
    }
  }

  sendMessage() {
    if (!this.canSend()) return;
    const message = this.draft().trim(),
      conversationId = this.conversationId();
    const id = this.runs().length + 1,
      messageId = this.nextId++,
      start = performance.now(),
      time = Date.now();
    const request: ChatRequest = { conversationId, message, ...this.profile() };
    this.messages.update((m) => [
      ...m,
      { id: messageId, runId: id, role: 'user', content: message, time },
    ]);
    this.runs.update((r) => [
      ...r,
      {
        id,
        time,
        status: 'Running',
        duration: null,
        request,
      },
    ]);
    this.selectedId.set(id);
    if (this.inspectorContent) this.inspectorContent.nativeElement.scrollTop = 0;
    this.draft.set('');
    this.errorMessage.set('');
    this.isLoading.set(true);
    this.scroll();
    this.editor?.nativeElement.focus();
    this.service
      .sendMessage(request)
      .pipe(
        takeUntil(this.sessionChange),
        takeUntilDestroyed(this.destroyRef),
        finalize(() => {
          this.isLoading.set(false);
          this.scroll();
        }),
      )
      .subscribe({
        next: (response) => {
          this.messages.update((m) => [
            ...m,
            {
              id: this.nextId++,
              runId: id,
              model: request.model,
              role: 'assistant',
              content: response.message,
              time: Date.now(),
              issues: this.responseIssues(response),
            },
          ]);
          this.updateRun(id, {
            status:
              this.responseIssues(response).length ||
              (response.agentTerminationReason && response.agentTerminationReason !== 'COMPLETED')
                ? 'Warning'
                : 'Completed',
            response,
            duration: Math.round(performance.now() - start),
            remainingToolCalls: response.remainingToolCalls,
            remainingIterations: response.remainingIterations,
          });
        },
        error: (error) => {
          this.errorMessage.set(
            'Nem érkezett válasz. A backend már feldolgozhatta az üzenetet; az újraküldés ismétlést okozhat.',
          );
          this.messages.update((m) =>
            m.map((v) => (v.id === messageId ? { ...v, failed: true } : v)),
          );
          if (!this.draft()) this.draft.set(message);
          this.updateRun(id, {
            status: 'Failed',
            duration: Math.round(performance.now() - start),
            error: {
              status: error.status ?? null,
              message: error.message ?? 'Unknown error',
              body: error.error ?? null,
            },
          });
        },
      });
  }
  profileLabel(model: LlmModel, think: boolean): string {
    if (model === LUNA_MODEL) return 'OpenAI · alapértelmezett';
    if (model === 'gpt-oss:20b') return think ? 'Erős gondolkodás · high' : 'Normál · low';
    return think ? 'Erős gondolkodás · bekapcsolva' : 'Normál · kikapcsolva';
  }
  finalDoneReason(response?: ChatResponse): string | null {
    const telemetry = response?.llmTelemetry;
    return telemetry?.complete ? (telemetry.calls?.at(-1)?.doneReason ?? null) : null;
  }
  responseIssues(response?: ChatResponse): string[] {
    if (!response) return [];
    const issues = new Set(response.agentResponseIssues ?? []);
    if (this.finalDoneReason(response) === 'length') issues.add('MODEL_OUTPUT_TRUNCATED');
    if (!response.message?.trim()) issues.add('MODEL_RESPONSE_EMPTY');
    return [...issues];
  }
  issueLabel(issue: string): string {
    switch (issue) {
      case 'MODEL_OUTPUT_TRUNCATED':
        return 'Csonkolt válasz: a modell elérte a generálási korlátot.';
      case 'MODEL_RESPONSE_EMPTY':
        return 'Üres válasz: nem érkezett megjeleníthető szöveg.';
      default:
        return 'Modelljelzés: ' + issue;
    }
  }
  private updateRun(id: number, changes: Partial<Run>) {
    this.runs.update((r) => r.map((v) => (v.id === id ? { ...v, ...changes } : v)));
  }
  backToHome() {
    void this.router.navigate(['/']);
  }
  onInputKeydown(e: KeyboardEvent) {
    if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
      e.preventDefault();
      if (!e.repeat) this.sendMessage();
    }
  }
  private scroll() {
    requestAnimationFrame(() => {
      const e = this.messageList?.nativeElement;
      if (e) e.scrollTop = e.scrollHeight;
    });
  }
  exportTrace() {
    const blob = new Blob(
      [
        JSON.stringify(
          { conversationId: this.conversationId(), source: 'browser-http', runs: this.runs() },
          null,
          2,
        ),
      ],
      { type: 'application/json' },
    );
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'cortis-trace.json';
    a.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  }
}
