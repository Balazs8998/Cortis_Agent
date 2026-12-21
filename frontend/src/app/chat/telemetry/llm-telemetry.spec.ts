import {
  durationSegments,
  summarizeTelemetry,
  tokensPerSecond,
  type LlmCallTelemetry,
} from './llm-telemetry';

const initial: LlmCallTelemetry = {
  kind: 'INITIAL',
  provider: 'ollama',
  model: 'qwen3.5:4b',
  status: 'EMPTY_RESPONSE',
  inputTokens: 2846,
  outputTokens: 0,
  durationMs: 4120,
  cost: { amount: 0, currency: 'EUR' },
};
const retry: LlmCallTelemetry = {
  kind: 'RETRY',
  provider: 'ollama',
  model: 'qwen3.5:4b',
  status: 'SUCCESS',
  doneReason: 'stop',
  inputTokens: 2846,
  outputTokens: 528,
  durationMs: 10960,
  generationDurationMs: 8330,
  promptEvalDurationMs: 2410,
  loadDurationMs: 0,
  cost: { amount: 0, currency: 'EUR' },
};

describe('LLM telemetry', () => {
  it('aggregates calls including retry, even when output is zero', () => {
    const view = summarizeTelemetry({ llmTelemetry: { complete: true, calls: [initial, retry] } });
    expect(view).toMatchObject({
      scope: 'run',
      callCount: 2,
      retryCount: 1,
      inputTokens: 5692,
      outputTokens: 528,
      totalTokens: 6220,
      durationMs: 15080,
      cost: { amount: 0, currency: 'EUR' },
    });
    expect(tokensPerSecond(retry)).toBeCloseTo(63.385, 2);
    expect(durationSegments(retry).reduce((sum, segment) => sum + segment.percent, 0)).toBeCloseTo(
      100,
    );
  });

  it('does not present legacy final-response data as an execution total', () => {
    const view = summarizeTelemetry({
      promptEvalCount: 100,
      evalCount: 25,
      evalDuration: 500_000_000,
    });
    expect(view).toMatchObject({
      scope: 'last-response',
      callCount: null,
      retryCount: null,
      totalTokens: 125,
      durationMs: null,
      cost: null,
    });
    expect(tokensPerSecond(view.calls[0])).toBe(50);
  });

  it('does not invent missing token counts, durations or costs', () => {
    const view = summarizeTelemetry({
      llmTelemetry: { complete: false, calls: [initial, { kind: 'RETRY', inputTokens: 20 }] },
    });
    expect(view).toMatchObject({
      scope: 'partial',
      callCount: 2,
      inputTokens: 2866,
      outputTokens: null,
      totalTokens: null,
      durationMs: null,
      cost: null,
    });
    expect(summarizeTelemetry()).toMatchObject({
      scope: 'unavailable',
      totalTokens: null,
      callCount: null,
    });
    expect(durationSegments({ kind: 'RETRY', durationMs: 200, generationDurationMs: 300 })).toEqual(
      [],
    );
  });

  it('does not add charges in different currencies', () => {
    const view = summarizeTelemetry({
      llmTelemetry: {
        complete: true,
        calls: [initial, { ...retry, cost: { amount: 0.02, currency: 'USD' } }],
      },
    });
    expect(view.cost).toBeNull();
  });
});
