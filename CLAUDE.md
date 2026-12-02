# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Start infrastructure (RabbitMQ, pgvector on 5433, plain postgres on 5432)
docker compose -f server/docker-compose.infra.yml up -d

# Build everything
./gradlew build

# Run the backend (single Spring Boot app assembling all services, port 8080)
./gradlew :server:app:bootRun

# Run all tests / one module's tests
./gradlew test
./gradlew :server:services:file-service:test

# Run a single test class / method
./gradlew :server:services:file-service:test --tests "com.petanjek.rag_example.file.web.FileControllerTest"
./gradlew :server:services:file-service:test --tests "com.petanjek.rag_example.file.web.FileControllerTest.acceptsAllowedFileTypeAndStoresIt"

# Frontend (Vite dev server, proxies /api to localhost:8080)
cd client && npm install && npm run dev
cd client && npm run build
cd client && npm run lint
```

## Project Layout

Gradle multi-module build (root `settings.gradle.kts`, shared conventions in root `build.gradle.kts`):

| Module | Purpose |
|--------|---------|
| `server:app` | The only `@SpringBootApplication` (`RagExampleApplication`). Wires all services, holds `application.yaml` and Liquibase `master.xml`. |
| `server:services:file-service` | Document upload/storage, `file_metadata`, ingestion into the vector store via RabbitMQ (`/api/documents`). |
| `server:services:chat-service` | RAG chat over SSE (`POST /api/ai-chat/{conversationId}`), Spring AI `ChatClient` + `spring-ai-rag`. |
| `server:services:conversation-service` | Conversations and message history, chat memory (`/api/conversations`). |
| `server:services:rabbitmq` | Thin wrapper over the raw `amqp-client` (not Spring AMQP): `RabbitMQPublisher`, `RabbitMQConsumer`, `RabbitMQConfig`, plus the AOP-based transactional outbox (`outbox` package). |
| `server:services:kafka:producer` | Kafka transactional outbox: `@PublishToOutbox(topic)` on methods returning an `Event`, `kafka_outbox_message` table, `KafkaOutboxRelay`. |
| `client/` | React 19 + Vite + TypeScript + Tailwind 4 + shadcn-style UI (`src/components/ui`). Pages: Home, AskAi, ManageKnowledge. |

Service modules are `java-library` modules with no Spring Boot main class; slice tests bootstrap via a test-only `@SpringBootApplication` (e.g. `FileServiceTestApplication`).

## Tech Stack

- **Java 25** with **Spring Boot 4.0.3**
- **Spring AI 2.0.1** — Google GenAI (Gemini) for chat and embeddings, `PgVectorStore`, PDF document reader, RAG advisors
- **Spring Data JDBC** — persistence layer (not JPA/Hibernate)
- **Spring Web MVC** — REST API + SSE streaming
- **SpringDoc OpenAPI 3.0.2** — Swagger UI at `/swagger-ui.html`
- **PostgreSQL + pgvector** — relational data and vector similarity search
- **Liquibase** — schema migrations
- **RabbitMQ 4** — file ingestion work queue (raw `com.rabbitmq:amqp-client`)

## Architecture

1. **Ingest flow** — Upload via `POST /api/documents` → file stored on disk under `uploads/`, `file_metadata` row created with `vectorization_status = IN_PROGRESS` → absolute path published to RabbitMQ exchange `file`, routing key `file.ingest` → `FileIngestionListener` consumes it, reads/chunks/embeds the document via `VectoreStoreService` into Spring AI's `vector_store` table → status set to `SUCCESS` (or `FAILED` once retries are exhausted). `POST /api/documents/{id}/vectorize` re-triggers ingestion.
2. **Chat flow** — `POST /api/ai-chat/{conversationId}` → `RAGChatService` loads history via `ChatMemoryLoader`, retrieves nearest chunks from the vector store, streams Gemini tokens back as SSE (`ChatTokenEvent` / `ChatErrorEvent`) → turn persisted through `ConversationService`.

3. **Transactional outbox** — Annotate a service method with `@PublishToOutbox(exchange, routingKey, payload)` (rabbitmq `outbox` package); `payload` is SpEL over the method's arguments and `#result` (e.g. `FileMetadataService.create` → `#result.absolutePath()`). `OutboxPublishAspect` requires an active transaction, runs the method, then inserts an `outbox_message` row in the same transaction. `OutboxRelay` (`@Scheduled`, 1s, no transaction) is the only caller of `RabbitMQPublisher.publish`; it publishes pending rows in id order and deletes them. Callers need `@Transactional` around the call (e.g. `FileController.upload`). The Kafka twin is `@PublishToOutbox(topic)` (`kafka.producer.outbox`), with no SpEL: the annotated method must return an `Event` (`eventId`, `schemaVersion`, `occurredAt`, `key()`), which is serialized to JSON with Boot's `JsonMapper` and stored in `kafka_outbox_message` under `key()` as the Kafka record key (e.g. `ChatTurnRecorder.record` → `ChatTurn`). `@Transactional` may sit on the same method. `KafkaOutboxRelay` sends rows via `KafkaTemplate.send(...).get()`. Never annotate `updateVectorizationStatus` — the ingestion listener calls it, which would re-queue ingestion forever.

### RabbitMQ retry topology (`RabbitMQConsumer`)

For a queue `Q` on exchange `E`:
- `Q` — quorum queue, dead-letters to `E.dlx` on reject.
- `Q.retry` on `E.retry` — no consumers, `x-message-ttl` = 5s, dead-letters back to `E` (delayed retry).
- `Q.dlq` on `E.dlx` — final parking queue.

Failures are republished to `E.retry` with an incremented `x-retry-attempts` header; after `MAX_RETRIES` (2) the message is rejected to the DLQ and the `onFailure` callback runs.

## Database Schema

Migrations live in each service's `src/main/resources/db/changelog/<service>/` and are pulled in by `includeAll` from `server/app/src/main/resources/db/changelog/master.xml`. Numbering is global across services.

| Migration | Module | Description |
|-----------|--------|-------------|
| `001-init_vector.xml` | file-service | Enables `vector`, `hstore`, `uuid-ossp` extensions |
| `002-init-file-metadata-table.xml` | file-service | Creates `file_metadata` |
| `003-init-conversation-tables.xml` | conversation-service | Creates `conversation`, `conversation_message` |
| `004-add-file-metadata-vectorization-status.xml` | file-service | Adds `file_metadata.vectorization_status` (`IN_PROGRESS`/`SUCCESS`/`FAILED`) |
| `005-init-outbox-message-table.xml` | rabbitmq | Creates `outbox_message` (transactional outbox) |
| `006-init-kafka-outbox-message-table.xml` | kafka:producer | Creates `kafka_outbox_message` (Kafka transactional outbox) |
| `007-init-rag-analytics-tables.xml` | kafka:consumer | Creates `rag_turn`, `rag_hit` and views `v_rag_document_hits`, `v_rag_grounding_daily`, `v_rag_knowledge_gaps` |
| `008-add-rag-turn-similarity-threshold.xml` | kafka:consumer | Adds `rag_turn.similarity_threshold` (existing rows default to 0.6) |

The `vector_store` table is created by Spring AI (`spring.ai.vectorstore.pgvector.initialize-schema: true`, 1536 dimensions), not by Liquibase.

## Important Notes

- **Package name**: `com.petanjek.rag_example` (sub-packages per service: `.file`, `.chat`, `.conversation`, `.rabbitmq`).
- **Spring Data JDBC (not JPA)**: Domain aggregates must follow JDBC conventions — no `@Entity`, use `@Table` / `@Id` from `org.springframework.data.annotation` and `org.springframework.data.relational.core.mapping`.
- **Database config required**: `@SpringBootTest` in `server:app` needs a running PostgreSQL; service-module tests use slices with mocks.
- **Local infra**: pgvector at `jdbc:postgresql://localhost:5433/rag-example` (`postgres`/`postgres`); RabbitMQ at `localhost:5672` (`guest`/`guest`), management UI at `http://localhost:15672`.
- **Design docs**: Architecture decisions are recorded in `docs/plans/` (e.g. the proposed Kafka chat-analytics design).
- **No code comments from Claude**: Claude must never add comments of any kind to code, including Javadoc and `@author` tags. Write self-documenting code instead: intention-revealing names, small well-named methods, constants over magic values. Only the user adds comments; never remove or rewrite comments the user wrote.
- **No co-author attribution**: Do not add `Co-Authored-By` lines or any other Claude attribution to commits or PRs.
- **Variable naming**: Name variables after their type in camelCase (`FileMetadata fileMetadata`, `StoredFile storedFile`); use the plural for collections (`List<FileMetadata> fileMetadatas`).