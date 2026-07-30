# Enterprise RAG Engine

[![Build](https://img.shields.io/badge/build-passing-brightgreen)]()
[![Java](https://img.shields.io/badge/Java-21-blue)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-green)](https://spring.io/projects/spring-boot)
[![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.13-orange)](https://www.rabbitmq.com/)
[![Redis](https://img.shields.io/badge/Redis-7.2-red)](https://redis.io/)

## Architecture

```
┌──────────────┐     ┌───────────────────┐     ┌────────────────┐
│  REST API    │────▶│  Application      │────▶│  Domain        │
│  (Controller)│     │  (Use Cases)      │     │  (Entities)    │
└──────────────┘     └───────────────────┘     └────────────────┘
       │                       │                        │
       │                 ┌─────┴──────┐                  │
       │                 │   Ports    │                  │
       │                 │ (In/Out)   │                  │
       │                 └─────┬──────┘                  │
       │                       │                        │
┌──────┴───────────────────────┴────────────────────────┴──────┐
│                    Infrastructure                              │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐  ┌──────────────┐  │
│  │ RabbitMQ │  │  Redis   │  │   LLM    │  │   REST       │  │
│  │  Events  │  │ Storage  │  │  Service │  │   Adapters   │  │
│  └──────────┘  └──────────┘  └──────────┘  └──────────────┘  │
└───────────────────────────────────────────────────────────────┘
```

## RAG Flow

1. **Ingest**: Document received via `POST /api/documents/ingest`
2. **Chunking**: Document split into overlapping chunks (configurable size/overlap)
3. **Embeddings**: Each chunk converted to vector embedding
4. **Storage**: Document, chunks, and embeddings stored in Redis
5. **Event**: Document event published to RabbitMQ for async processing
6. **Search**: Query embedded, similar vectors found via cosine similarity
7. **Context Assembly**: Top-K chunks assembled into LLM context
8. **Generation**: LLM generates answer grounded in retrieved context

## Tech Stack

- **Java 21** — Records, Pattern Matching, Virtual Threads, Text Blocks
- **Spring Boot 3.3.5** — Web, Validation, AMQP, Redis, Actuator
- **RabbitMQ 3.13** — Async document event processing
- **Redis 7.2** — Document/chunk/embedding storage, vector similarity search
- **Clean Architecture** — Domain/Application/Infrastructure layers
- **Testcontainers** — Integration testing with real RabbitMQ/Redis

## API Documentation

### Ingest Document
```
POST /api/documents/ingest
Content-Type: application/json

{
  "content": "Your document text here...",
  "metadata": {
    "source": "web",
    "author": "user",
    "category": "technical"
  }
}

Response 201:
{
  "documentId": "uuid",
  "status": "SUCCESS",
  "message": "Document ingested and indexed successfully",
  "timestamp": "2026-07-28T22:00:00Z"
}
```

### Search
```
POST /api/search
Content-Type: application/json

{
  "text": "What is the document about?",
  "filters": { "category": "technical" },
  "topK": 5
}

Response 200:
{
  "answer": "Based on the provided context...",
  "results": [
    {
      "content": "chunk text...",
      "score": 0.95,
      "chunkIndex": 2
    }
  ],
  "metadata": {
    "model": "gpt-4o-mini",
    "promptTokens": 150,
    "completionTokens": 120,
    "latencyMs": 450
  },
  "timestamp": "2026-07-28T22:00:01Z"
}
```

### Health Check
```
GET /api/health
Response: OK
```

## Setup

### Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose (for RabbitMQ and Redis)

### Running Locally

```bash
# Start dependencies
docker compose up -d rabbitmq redis

# Build and run
mvn clean spring-boot:run

# With all services
docker compose up --build
```

### Configuration

Copy `.env.example` to `.env` and configure:

```env
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
REDIS_HOST=localhost
REDIS_PORT=6379
OPENAI_API_KEY=sk-your-key-here
```

### Build

```bash
mvn clean verify
```

## Project Structure

```
src/main/java/com/enterpriserag/
├── domain/
│   ├── entity/          # Enterprise records
│   │   ├── Document.java
│   │   ├── Chunk.java
│   │   ├── Embedding.java
│   │   ├── Query.java
│   │   └── SearchResult.java
│   └── service/         # Domain services
│       ├── ChunkingService.java
│       ├── EmbeddingService.java
│       └── SimilarityService.java
├── application/
│   ├── port/
│   │   ├── input/       # Inbound ports
│   │   ├── output/      # Outbound ports
│   │   └── event/       # Event definitions
│   └── usecase/         # Application services
│       ├── IngestDocumentService.java
│       └── SearchService.java
└── infrastructure/
    ├── adapter/
    │   ├── amqp/         # RabbitMQ integration
    │   ├── persistence/  # Redis repositories
    │   ├── llm/          # LLM integration
    │   └── rest/         # REST controllers
    └── config/           # App configuration
```

## License

MIT
