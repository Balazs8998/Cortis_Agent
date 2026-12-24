import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { OllamaChatService } from './ollama-chat.service';

describe('OllamaChatService profile contract', () => {
  let service: OllamaChatService;
  let http: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(OllamaChatService);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());
  it('creates a conversation through the agent endpoint', () => {
    const conversationId = '123e4567-e89b-42d3-a456-426614174000';

    service.createConversation().subscribe((value) => {
      expect(value).toBe(conversationId);
    });

    const request = http.expectOne('/api/agent/conversations');
    expect(request.request.method).toBe('POST');
    expect(request.request.responseType).toBe('text');
    request.flush(conversationId);
  });
  it('posts false as a boolean and retains backend diagnostics', () => {
    const response = {
      conversationId: 'conversation',
      message: 'partial',
      agentResponseIssues: ['MODEL_OUTPUT_TRUNCATED'],
      llmTelemetry: { complete: true, calls: [{ kind: 'INITIAL', doneReason: 'length' }] },
    };
    service
      .sendMessage({
        conversationId: 'conversation',
        message: 'question',
        provider: 'OLLAMA',
        model: 'gpt-oss:20b',
        think: false,
      })
      .subscribe((value) => {
        expect(value).toEqual(response);
      });
    const request = http.expectOne('/api/agent/chat');
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      conversationId: 'conversation',
      message: 'question',
      provider: 'OLLAMA',
      model: 'gpt-oss:20b',
      think: false,
    });
    request.flush(response);
  });
  it('sends the selected OpenAI profile to the same endpoint', () => {
    const payload = {
      conversationId: 'session',
      message: 'hello',
      provider: 'OPENAI',
      model: 'gpt-6-luna',
      think: false,
    } as const;
    service.sendMessage(payload).subscribe();
    const req = http.expectOne({ method: 'POST', url: '/api/agent/chat' });
    expect(req.request.body).toEqual(payload);
    req.flush({ message: 'hello' });
  });
});
