import { Component, computed, input, linkedSignal } from '@angular/core';
import { DatePipe } from '@angular/common';
import {
  LlmCallTelemetry,
  TelemetryResponse,
  durationSegments,
  metric,
  summarizeTelemetry,
  tokenTotal,
  tokensPerSecond,
} from './llm-telemetry';

@Component({
  selector: 'app-llm-telemetry-panel',
  imports: [DatePipe],
  templateUrl: './llm-telemetry-panel.html',
  styleUrl: './llm-telemetry-panel.css',
})
export class LlmTelemetryPanel {
  readonly response = input<TelemetryResponse>();
  readonly requestedModel = input<string>();
  readonly mode = input<'usage' | 'timeline'>('usage');
  readonly running = input(false);
  readonly view = computed(() => summarizeTelemetry(this.response(), this.requestedModel()));
  readonly selectedIndex = linkedSignal(() => Math.max(0, this.view().calls.length - 1));
  readonly active = computed(() => this.view().calls[this.selectedIndex()]);
  readonly segments = computed(() => (this.active() ? durationSegments(this.active()!) : []));
  readonly totalFor = tokenTotal;
  readonly speedFor = tokensPerSecond;

  number(value: number | null | undefined): string {
    const n = metric(value);
    return n === null
      ? '—'
      : new Intl.NumberFormat('en-US', { maximumFractionDigits: 1 }).format(n);
  }

  duration(value: number | null | undefined): string {
    const n = metric(value);
    return n === null ? '—' : n < 1000 ? `${this.number(n)} ms` : `${(n / 1000).toFixed(2)} s`;
  }

  cost(value: LlmCallTelemetry['cost']): string {
    const n = metric(value?.amount);
    if (n === null || !value?.currency) return '—';
    try {
      return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: value.currency,
        maximumFractionDigits: 8,
      }).format(n);
    } catch {
      return `${n} ${value.currency}`;
    }
  }

  share(input: number | null | undefined, output: number | null | undefined): number | null {
    const total = tokenTotal(input, output);
    return total === null || total === 0 ? null : (100 * input!) / total;
  }

  callLabel(call: LlmCallTelemetry): string {
    if (this.view().scope === 'last-response') return 'Last response';
    switch (call.kind) {
      case 'INITIAL':
        return 'Initial request';
      case 'ITERATION':
        return 'Agent iteration';
      case 'RETRY':
        return 'Retry';
      case 'FINALIZATION':
        return 'Finalization';
      default:
        return call.kind ?? 'LLM call';
    }
  }

  statusLabel(call: LlmCallTelemetry): string {
    return call.status === 'EMPTY_RESPONSE'
      ? 'Empty response'
      : call.status === 'INCOMPLETE'
        ? 'Incomplete'
        : call.status === 'TRUNCATED'
          ? 'Truncated'
          : call.status === 'FAILED'
            ? 'Failed'
            : call.status === 'TIMEOUT'
              ? 'Timeout'
              : (call.doneReason ?? call.status ?? '—');
  }

  warning(call: LlmCallTelemetry): boolean {
    return (
      ['EMPTY_RESPONSE', 'TRUNCATED', 'FAILED', 'TIMEOUT', 'INCOMPLETE'].includes(
        call.status ?? '',
      ) || call.doneReason === 'length'
    );
  }

  relativeTime(call: LlmCallTelemetry): string {
    const first = this.view().calls[0]?.startedAt,
      current = call.startedAt;
    if (!first || !current) return '—';
    const offset = Date.parse(current) - Date.parse(first);
    return Number.isFinite(offset) && offset >= 0 ? '+' + (offset / 1000).toFixed(2) + ' s' : '—';
  }
}
