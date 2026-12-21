# AgentChatResponse telemetry

The Inspector reads the following part of POST /api/agent/chat responses.
Only llmTelemetry.calls supplies LLM metrics. Overview uses the last recorded
doneReason only for complete telemetry. Agent-level issues remain available
independently through agentResponseIssues.

```json
{
  "llmTelemetry": {
    "complete": true,
    "calls": [
      {
        "kind": "INITIAL",
        "provider": "ollama",
        "model": "qwen3.5:4b",
        "status": "EMPTY_RESPONSE",
        "doneReason": "stop",
        "startedAt": "2026-12-21T10:00:00Z",
        "inputTokens": 100,
        "outputTokens": 0,
        "localDurationMs": 850,
        "promptEvalDurationMs": 350,
        "generationDurationMs": 400,
        "loadDurationMs": 0,
        "cost": { "amount": 0, "currency": "EUR" }
      },
      {
        "kind": "RETRY",
        "provider": "ollama",
        "model": "qwen3.5:4b",
        "status": "SUCCESS",
        "doneReason": "stop",
        "startedAt": "2026-12-21T10:00:00.850Z",
        "inputTokens": 137,
        "outputTokens": 63,
        "localDurationMs": 2150,
        "promptEvalDurationMs": 400,
        "generationDurationMs": 1600,
        "loadDurationMs": 0,
        "cost": { "amount": 0, "currency": "EUR" }
      }
    ]
  }
}
```

- Calls are listed in execution order; include normal iterations, retries and
  finalization, even when generation fails. `kind`: INITIAL, ITERATION, RETRY,
  FINALIZATION. `status`: SUCCESS, EMPTY_RESPONSE, TRUNCATED, FAILED, TIMEOUT,
  INCOMPLETE (optional). Keep the provider's raw `doneReason` separately.
- `complete` indicates that the list includes every attempt for this execution.
  False means the UI labels the data as partial.
- All timing fields in the telemetry object are milliseconds, including fractional
  milliseconds. The UI accepts localDurationMs (or durationMs) for elapsed call
  time and displays optional totalDurationMs separately as provider time.
  Missing elapsed time is shown as a dash; individual phases remain visible.
  `startedAt` is optional ISO-8601 UTC. Leave unknown fields null or absent.
- Token counts must be actual provider-reported usage, not estimates. Thinking
  tokens can be included in output depending on the provider's reported semantics.
- Cost is a provider API charge, including a known zero charge for local models if
  appropriate; not energy cost. Set a currency (ISO 4217) and a numeric amount.
  Unknown or mixed-currency totals are not displayed as zero.
- UI computes sums from call records, and generation speed from output tokens /
  generation seconds. A missing input anywhere makes that metric's total unknown.
  Total LLM time is the sum of call durations, not HTTP wall-clock duration.
- Missing telemetry shows an unavailable state. No synthetic calls are created.
- Failed HTTP calls currently have no telemetry unless they return the normal
  response structure; streaming and real-time events are not part of this change.

The two views use the same normalized data: LLM Usage summarizes the selected
execution and Timeline lets you inspect individual calls while retaining the
existing browser HTTP history.
