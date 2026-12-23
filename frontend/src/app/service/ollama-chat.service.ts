import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import type { TelemetryResponse } from '../chat/telemetry/llm-telemetry';

export const LUNA_MODEL = 'gpt-6-luna';
export const LLM_MODELS = ['qwen3.5:4b', 'qwen3:8b', 'gpt-oss:20b', LUNA_MODEL] as const;
export type LlmModel = (typeof LLM_MODELS)[number];

export interface ChatRequest {
  conversationId: string;
  message: string;
  model: LlmModel;
  think: boolean;
}

export interface ChatResponse extends TelemetryResponse {
  conversationId?: string;
  agentResponseIssues?: string[] | null;
  message: string;
  remainingToolCalls: number;
  remainingIterations: number;
  toolExecutionResults: ToolExecutionResult[];
  toolCalls: number;
  successful: number;
  failed: number;
  agentTerminationReason: AgentTerminationReason;
}

export type AgentTerminationReason =
  'COMPLETED' | 'ITERATION_LIMIT_REACHED' | 'TOOL_LIMIT_REACHED' | 'FAILED';

export type ToolExecutionStatus =
  'SUCCESS' | 'SUCCES' | 'FAILED' | 'SKIPPED' | 'REJECTED' | 'TIMEOUT';

export interface ToolExecutionResult {
  toolName: string;
  arguments: Record<string, unknown> | null;
  result: unknown;
  status: ToolExecutionStatus;
  deadlineExceeded: boolean | null;
  telemetry: ToolExecutionTelemetry;
  toolCallIndex: number | null;
}

export interface ToolExecutionTelemetry {
  startedAt: string | null;
  durationMs: number;
  startThreadId: number | null;
  startIsVirtual: boolean;
}

const UUID_PATTERN = /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i;

export function isConversationId(value: string): boolean {
  return UUID_PATTERN.test(value);
}

@Injectable({
  providedIn: 'root',
})
export class OllamaChatService {
  private readonly http = inject(HttpClient);

  private readonly chatUrl = '/api/agent/chat';

  private readonly conversationUrl = '/api/agent/conversations';

  createConversation(): Observable<string> {
    return this.http.post(this.conversationUrl, {}, { responseType: 'text' }).pipe(
      map((response) => {
        const conversationId = response.trim();

        if (!isConversationId(conversationId)) {
          throw new Error('Invalid conversation UUID');
        }

        return conversationId;
      }),
    );
  }

  sendMessage(
    conversationId: string,
    message: string,
    model: LlmModel = 'qwen3.5:4b',
    think: boolean = true,
  ): Observable<ChatResponse> {
    const request: ChatRequest = {
      conversationId,
      message,
      model,
      think,
    };

    return this.http.post<ChatResponse>(this.chatUrl, request);
  }
}
