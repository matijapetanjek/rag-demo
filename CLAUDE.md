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
./gradlew test --tests "com._anjek.rag_example.RagExampleApplicationTests"

# Run a single test method
./gradlew test --tests "com._anjek.rag_example.RagExampleApplicationTests.contextLoads"

# Clean build
./gradlew clean build
```

## Tech Stack

- **Java 25** with **Spring Boot 4.0.3**
- **Spring Data JDBC** — persistence layer (not JPA/Hibernate)
- **Spring GraphQL** — GraphQL API
- **Spring Web MVC** — REST API
- **SpringDoc OpenAPI 3.0.2** — Swagger UI at `/swagger-ui.html`
- **PostgreSQL** — database (runtime only; requires a running Postgres instance)
- **RestClient** — HTTP client for outbound calls

## Architecture Intent

This project is a RAG (Retrieval-Augmented Generation) example application. It is currently a scaffold — no domain code exists yet beyond the entry point.

The intended architecture is:
- Ingest documents, embed them, and store embeddings in PostgreSQL (pgvector expected)
- Retrieve relevant chunks via vector similarity search at query time
- Augment LLM prompts with retrieved context before generating responses

## Important Notes

- **Package name**: `com._anjek.rag_example` — the original `com.5anjek.rag-example` was invalid Java. All new code must use `com._anjek.rag_example`.
- **Spring Data JDBC (not JPA)**: Domain aggregates must follow JDBC conventions — no `@Entity`, use `@Table` / `@Id` from `org.springframework.data.annotation` and `org.springframework.data.relational.core.mapping`.
- **Database config required**: Tests annotated `@SpringBootTest` will fail without a PostgreSQL datasource configured. Add `application-test.yaml` or use Testcontainers to supply a test database.
