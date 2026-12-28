# CORTIS Agent

CORTIS is a personal, long-term software engineering project focused on building an extensible AI agent. The goal is to separate agent execution, language model integration, tools, and conversation state so that new capabilities can be added without rewriting the core.

I use this project to deepen my understanding of Java, backend architecture, API integration, concurrency, and AI systems. I lead the design and implementation myself and use AI for technical discussion, documentation research, learning, code review, and occasional implementation assistance.

**Status:** Active development. This is a learning project and a portfolio reference, not a production-ready application.

## Technology stack

- **Backend:** Java 21, Spring Boot 4, Maven, REST API
- **Frontend:** Angular 22, TypeScript, RxJS
- **LLM integration:** Ollama Chat API, OpenAI Responses API
- **Web search:** SearXNG
- **Concurrency:** Java virtual threads, executors, concurrent collections and per-conversation locking
- **Testing:** Vitest for frontend unit and component tests

## Architecture

```text
Angular workspace
        |
        v
Agent REST API
        |
        v
AgentService -------- ConversationService / ConversationMemory
   |        |
   |        +-------- ToolExecutorService --> ToolRegistry
   |                                           |-- Web search (SearXNG)
   |                                           +-- Calculator (addition)
   v
LlmProvider
   |-- Ollama client + mapper --> Ollama API
   +-- OpenAI client + mapper --> OpenAI Responses API
```

The agent works with its own request and response models rather than depending directly on provider-specific API objects. Each provider adapter maps between these internal models and its external API protocol.

The execution loop coordinates model requests and tool execution. Tool calls can follow one another across iterations, while multiple approved calls in a single batch are executed concurrently using virtual threads.

Conversation history is stored in memory and identified by UUID. Requests to the same conversation are serialized, while separate conversations have independent locks.

## Implemented features

The following functionality is present in the `main` branch:

- Conversation creation and chat through a REST API.
- Iterative agent execution with Ollama, including tool calls and tool result feedback.
- Tool registry, web search integration and a simple addition tool.
- Iteration and tool-call budgets, per-tool deadlines, timeout handling and finalization when execution limits are reached.
- In-memory conversation management and per-conversation synchronization.
- Manual provider and model selection in the Angular workspace.
- Basic text-based OpenAI Responses API integration.
- Execution inspector with tool results, timings, token usage, execution status and JSON diagnostics export.
- Request validation and structured API error handling for supported exceptions.

The OpenAI adapter currently supports text conversations, not a complete OpenAI tool-calling cycle. Switching providers within an existing conversation with tool history is not fully supported. Diagnostic data is still being refined: provider attribution is not yet reliable for all calls, and cost values are placeholders rather than actual billing data. The inspector displays diagnostics returned by the backend, not a live execution stream. Conversation history does not survive a backend restart.

## Development status

The active development branch is [`feat/manual-provider-workspace`](https://github.com/Balazs8998/Cortis_Agent/tree/feat/manual-provider-workspace).

Work in progress:
- Simplifying internal response models and returning to a unified `LlmMessage` structure.
- Moving OpenAI output-item aggregation into the provider mapper.
- Preserving original provider responses separately from normalized internal data.
- Handling reasoning summaries, usage, completion states and provider errors.
- Completing OpenAI function calling, including call IDs and tool-result correlation.
- Normalizing error responses across providers and simplifying agent execution.

The development branch contains an ongoing DTO refactor and should not be treated as a runnable release until its integration is complete.

## Local development

### Prerequisites

- JDK 21
- Node.js compatible with Angular 22 (for example Node.js 24) and npm
- A running Ollama instance at `http://localhost:11434` for local model requests
- A running SearXNG instance at `http://localhost:8888` for web search

The current backend configuration requires an `OPENAI_API_KEY` environment variable at startup, even when using Ollama. A valid key and access to the configured OpenAI model are required for cloud requests. Never commit API keys.

### Backend

Use the main branch as the baseline while the refactor is in progress.

```bash
git clone https://github.com/Balazs8998/Cortis_Agent.git
cd Cortis_Agent
git switch main

# Required at startup; use a valid key for OpenAI requests.
# For Ollama-only use, a non-secret placeholder can be supplied instead.
export OPENAI_API_KEY="<your-api-key-or-local-placeholder>"

./mvnw spring-boot:run
```

In Ollama, install at least one of the model profiles currently supported by the project:

```bash
ollama pull qwen3.5:4b
# Alternatives: qwen3:8b or gpt-oss:20b
```

The backend runs at `http://localhost:8080` by default.

### Frontend

Open a second terminal in the project directory:

```bash
cd frontend
npm ci
npm start
```

Open `http://localhost:4200`. The Angular development server proxies API requests to the backend.

For frontend validation:

```bash
npm run build
npm test -- --watch=false
```

Frontend tests use mocked responses. Automated backend and end-to-end coverage are areas for further development.

## Roadmap

- Complete the OpenAI tool-calling protocol and provider-independent error handling.
- Improve dynamic provider and model routing, recovery strategies and execution diagnostics.
- Expand automated backend and integration tests.
- Integrate retrieval-augmented generation (RAG) and a vector database.
- Introduce persistent conversation storage and real-time execution monitoring.
- Add speech-to-text, text-to-speech and voice interaction.
- Extend the tool ecosystem and integrate external systems.

## Author

Balázs Réhm — Java backend / full-stack developer in training, with a professional background in CNC precision manufacturing.
