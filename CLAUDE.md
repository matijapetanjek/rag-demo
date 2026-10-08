# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Build the project
./gradlew build

# Run the application
./gradlew bootRun

# Run all tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.petanjek.rag_example.RagExampleApplicationTests"

# Run a single test method
./gradlew test --tests "com.petanjek.rag_example.RagExampleApplicationTests.contextLoads"

# Clean build
./gradlew clean build
```

## Tech Stack

- **Java 25** with **Spring Boot 4.0.3**
- **Spring Data JDBC** — persistence layer (not JPA/Hibernate)
- **Spring AI** — planned; will handle embedding generation and vector store integration
- **Spring GraphQL** — GraphQL API
- **Spring Web MVC** — REST API
- **SpringDoc OpenAPI 3.0.2** — Swagger UI at `/swagger-ui.html`
- **PostgreSQL + pgvector** — database with vector similarity search
- **Liquibase** — schema migrations (`src/main/resources/db/changelog/`)
- **RestClient** — HTTP client for outbound calls

## Architecture

RAG (Retrieval-Augmented Generation) application with two main flows:

1. **Ingest flow** — User uploads a document via browser UI → document is split into chunks → each chunk is embedded via an LLM embedding model → embeddings stored in `document_chunks` table (pgvector)
2. **Chat flow** — User sends a message → message is embedded → nearest chunks retrieved via vector similarity search → retrieved chunks injected into LLM prompt as context → response returned

## Database Schema

Migrations live in `src/main/resources/db/changelog/migrations/`, registered in `master.xml`.

| Migration | Description |
|-----------|-------------|
| `001-init_vector.xml` | Enables the `vector` pgvector extension |
| `002-create-document-chunks.xml` | Creates the `document_chunks` table |

```sql
CREATE TABLE document_chunks (
    id         BIGSERIAL    PRIMARY KEY,
    content    TEXT         NOT NULL,   -- raw chunk text returned to LLM
    embedding  VECTOR,                  -- no dimension; supports any model
    model_name VARCHAR(200) NOT NULL,   -- which embedding model produced this
    created_at TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
```

> `VECTOR` without a dimension cannot use HNSW/IVFFlat indexes. When an embedding model is fixed, add a migration to set the dimension and create the index.

## Important Notes

- **Package name**: `com._anjek.rag_example` — the original `com.5anjek.rag-example` was invalid Java. All new code must use `com._anjek.rag_example`.
- **Spring Data JDBC (not JPA)**: Domain aggregates must follow JDBC conventions — no `@Entity`, use `@Table` / `@Id` from `org.springframework.data.annotation` and `org.springframework.data.relational.core.mapping`.
- **Database config required**: Tests annotated `@SpringBootTest` will fail without a PostgreSQL datasource configured. Add `application-test.yaml` or use Testcontainers to supply a test database.
- **Local DB**: `jdbc:postgresql://localhost:5433/rag-example`, user `postgres`, password `postgres`.
- **Design docs**: Architecture decisions are recorded in `docs/plans/`.