/** Optional backend telemetry returned for one agent execution, in call order. */
export interface LlmExecutionTelemetry {
  /** True when all provider-call attempts in this execution are represented. */
  complete: boolean;
  calls: LlmCallTelemetry[];
}

export interface LlmCallTelemetry {
  kind: 'INITIAL' | 'ITERATION' | 'RETRY' | 'FINALIZATION';
  provider?: string | null;
  model?: string | null;
  status?: 'SUCCESS' | 'EMPTY_RESPONSE' | 'TRUNCATED' | 'FAILED' | 'TIMEOUT' | 'INCOMPLETE' | null;
  doneReason?: string | null;
  startedAt?: string | null;
  inputTokens?: number | null;
  outputTokens?: number | null;
  /** Measured elapsed time for this provider call, in milliseconds. */
  durationMs?: number | null;
  promptEvalDurationMs?: number | null;
  generationDurationMs?: number | null;
  loadDurationMs?: number | null;
  /** Provider API charge, not local hardware/electricity cost. */
  cost?: { amount: number; currency: string } | null;
}

export interface TelemetryResponse {
  llmTelemetry?: LlmExecutionTelemetry | null;
  evalCount?: number | null;
  promptEvalCount?: number | null;
  /** Legacy Ollama generation duration, in nanoseconds. */
  evalDuration?: number | null;
  doneReason?: string | null;
}

export interface TelemetryView {
  scope: 'run' | 'partial' | 'last-response' | 'unavailable';
  calls: LlmCallTelemetry[];
  callCount: number | null;
  retryCount: number | null;
  inputTokens: number | null;
  outputTokens: number | null;
  totalTokens: number | null;
  durationMs: number | null;
  cost: { amount: number; currency: string } | null;
}

export function metric(value: number | null | undefined): number | null {
  return typeof value === 'number' && Number.isFinite(value) && value >= 0 ? value : null;
}

function sum(
  calls: LlmCallTelemetry[],
  get: (call: LlmCallTelemetry) => number | null | undefined,
) {
  let total = 0;
  for (const call of calls) {
    const value = metric(get(call));
    if (value === null) return null;
    total += value;
  }
  return total;
}

export function tokenTotal(input: number | null | undefined, output: number | null | undefined) {
  const a = metric(input),
    b = metric(output);
  return a === null || b === null ? null : a + b;
}

export function tokensPerSecond(call: LlmCallTelemetry): number | null {
  const tokens = metric(call.outputTokens),
    duration = metric(call.generationDurationMs);
  return tokens === null || duration === null || duration === 0 ? null : (tokens * 1000) / duration;
}

export function summarizeTelemetry(
  response?: TelemetryResponse,
  requestedModel?: string,
): TelemetryView {
  const telemetry = response?.llmTelemetry;
  const legacy =
    response &&
    [response.promptEvalCount, response.evalCount, response.evalDuration].some(
      (value) => metric(value) !== null,
    );
  const scope =
    telemetry && Array.isArray(telemetry.calls)
      ? telemetry.complete === true
        ? 'run'
        : 'partial'
      : legacy
        ? 'last-response'
        : 'unavailable';
  const calls: LlmCallTelemetry[] =
    scope === 'run' || scope === 'partial'
      ? telemetry!.calls
      : scope === 'last-response'
        ? [
            {
              kind: 'FINALIZATION',
              model: requestedModel,
              inputTokens: response?.promptEvalCount,
              outputTokens: response?.evalCount,
              generationDurationMs:
                metric(response?.evalDuration) === null
                  ? null
                  : response!.evalDuration! / 1_000_000,
              doneReason: response?.doneReason,
            },
          ]
        : [];
  const hasData = scope === 'run' || calls.length > 0;
  const inputTokens = hasData ? sum(calls, (c) => c.inputTokens) : null;
  const outputTokens = hasData ? sum(calls, (c) => c.outputTokens) : null;
  const currency = calls[0]?.cost?.currency;
  const costAmount =
    scope !== 'last-response' && currency && calls.every((c) => c.cost?.currency === currency)
      ? sum(calls, (c) => c.cost?.amount)
      : null;
  return {
    scope,
    calls,
    callCount: scope === 'run' || scope === 'partial' ? calls.length : null,
    retryCount:
      scope === 'run' || scope === 'partial'
        ? calls.filter((c) => c.kind === 'RETRY').length
        : null,
    inputTokens,
    outputTokens,
    totalTokens: tokenTotal(inputTokens, outputTokens),
    durationMs: hasData ? sum(calls, (c) => c.durationMs) : null,
    cost: costAmount !== null && currency ? { amount: costAmount, currency } : null,
  };
}

export interface DurationSegment {
  label: string;
  value: number;
  percent: number;
  color: string;
}

export function durationSegments(call: LlmCallTelemetry): DurationSegment[] {
  const total = metric(call.durationMs);
  if (!total) return [];
  const data = [
    { label: 'Model load', value: metric(call.loadDurationMs), color: '#91a5bd' },
    { label: 'Prompt evaluation', value: metric(call.promptEvalDurationMs), color: '#91e6f4' },
    { label: 'Generation', value: metric(call.generationDurationMs), color: '#44c6e4' },
  ];
  const known = data.reduce((n, d) => n + (d.value ?? 0), 0);
  // Don't draw a misleading breakdown from inconsistent or missing timings.
  if (!known || known > total + 0.001) return [];
  const parts = [
    ...data,
    {
      label: data.some((d) => d.value === null) ? 'Unclassified / unavailable' : 'Other',
      value: Math.max(0, total - known),
      color: '#52657d',
    },
  ];
  return parts
    .filter((d) => d.value !== null && d.value > 0)
    .map((d) => ({ ...d, value: d.value!, percent: (100 * d.value!) / total }));
}
