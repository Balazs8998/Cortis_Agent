import {
  AfterViewInit,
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
import { finalize } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  OllamaChatService,
  isConversationId,
  ChatResponse,
  ChatRequest,
  LlmModel,
  LLM_MODELS,
  LUNA_MODEL,
} from '../service/ollama-chat.service';
import { Panel } from '../workspace/panel';
import { LlmTelemetryPanel } from './telemetry/llm-telemetry-panel';

interface Message {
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
  imports: [FormsModule, DatePipe, JsonPipe, Panel, LlmTelemetryPanel],
  templateUrl: './chat.html',
  styleUrls: ['./chat.css', './inspector.css', './profiles.css'],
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
  readonly conversationId = signal('');
  readonly draft = signal('');
  readonly models = LLM_MODELS;
  readonly model = signal<LlmModel>('qwen3.5:4b');
  readonly isLuna = computed(() => this.model() === LUNA_MODEL);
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
  readonly inspectorExpanded = signal(false);
  readonly tabs = ['Overview', 'Messages', 'LLM Usage', 'Timeline', 'Tools', 'Raw'];
  readonly role = signal('all');
  readonly filteredMessages = computed(() =>
    this.messages().filter((m) => this.role() === 'all' || m.role === this.role()),
  );
  private nextId = 1;
  constructor() {
    const id = this.route.snapshot.paramMap.get('conversationId');
    if (id && isConversationId(id)) this.conversationId.set(id);
    else void this.router.navigate(['/']);
  }
  ngAfterViewInit() {
    setTimeout(() => this.arrange());
  }
  @HostListener('window:resize') arrange() {
    if (!this.desktop) return;
    const { clientWidth: w, clientHeight: h } = this.desktop.nativeElement;
    const left = Math.round((w - 18) * (this.inspectorExpanded() && w >= 1100 ? 0.25 : 0.54));
    this.chatPanel.arrange(0, 0, left, h);
    this.inspectorPanel.arrange(left + 18, 0, w - left - 18, h);
  }
  toggleInspectorLayout() {
    this.inspectorExpanded.update((expanded) => !expanded);
    this.arrange();
  }
  resetLayout() {
    this.inspectorExpanded.set(false);
    this.arrange();
  }
  sendMessage() {
    const message = this.draft().trim(),
      conversationId = this.conversationId();
    if (!message || !conversationId || this.isLoading()) return;
    const id = this.nextId++,
      start = performance.now(),
      time = Date.now();
    const model = this.model(),
      think = this.isLuna() ? false : this.think();
    this.messages.update((m) => [...m, { id, role: 'user', content: message, time }]);
    this.runs.update((r) => [
      ...r,
      {
        id,
        time,
        status: 'Running',
        duration: null,
        request: { conversationId, message, model, think },
      },
    ]);
    this.selectedId.set(id);
    this.draft.set('');
    this.errorMessage.set('');
    this.isLoading.set(true);
    this.scroll();
    this.service
      .sendMessage(conversationId, message, model, think)
      .pipe(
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
          this.messages.update((m) => m.map((v) => (v.id === id ? { ...v, failed: true } : v)));
          this.draft.set(message);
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
      this.sendMessage();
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
