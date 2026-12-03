Demo project of RAG implemented with Spring AI paired with RabbitMQ for handling long async tasks (e.g. document embeddings) and Kafka for RAG analytics

## Running locally

Requirements: Docker, Java 25, Node.js/npm and a Gemini API key.

```bash
./start.sh
```

The script:

1. Asks for the Gemini API key (skipped if `GOOGLE_API_KEY` is already set).
2. Asks for the Postgres user and password; press Enter to use the default `postgres`/`postgres`.
3. Starts the infrastructure with Docker Compose: pgvector (5433), Postgres (5432), RabbitMQ (5672, UI on 15672), Kafka (9092) and Kafka UI (8081).
4. Installs client dependencies on first run and starts the Vite dev server (http://localhost:5173).
5. Starts the backend on http://localhost:8080 (Swagger UI at `/swagger-ui.html`).

Press Ctrl+C to stop the backend and the client; the Docker containers keep running. Stop them with `docker compose -f server/docker-compose.infra.yml down`.

Postgres credentials are applied only when its data volume is first created. To switch to different credentials later, remove the volumes with `docker compose -f server/docker-compose.infra.yml down -v` (this deletes all data).
