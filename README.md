# Enterprise RAG Engine

![Java 21](https://img.shields.io/badge/Java-21-blue?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-green?logo=spring)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.13-orange?logo=rabbitmq)
![Redis](https://img.shields.io/badge/Redis-7.2-red?logo=redis)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker)
![Micrometer](https://img.shields.io/badge/Micrometer-1.13-brightgreen)
![Prometheus](https://img.shields.io/badge/Prometheus-2.53-E6522C)
![OpenTelemetry](https://img.shields.io/badge/OpenTelemetry-1.37-4A154B?logo=opentelemetry)

**Motor de Retrieval-Augmented Generation (RAG) empresarial.** Ingestão de documentos, chunking inteligente, embeddings vetoriais, busca semântica e geração de respostas contextualizadas via LLM — tudo com Clean Architecture.

---

## Sumário

- [Visão Geral](#visão-geral)
- [Arquitetura](#arquitetura)
- [Fluxo RAG](#fluxo-rag)
- [Funcionalidades](#funcionalidades)
- [Stack Tecnológica](#stack-tecnológica)
- [Pré-requisitos](#pré-requisitos)
- [Início Rápido](#início-rápido)
- [Documentação da API](#documentação-da-api)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Configuração](#configuração)
- [Testes](#testes)
- [Monitoramento](#monitoramento)
- [Contribuição](#contribuição)
- [Licença](#licença)

---

## Visão Geral

O Enterprise RAG Engine permite que empresas construam sistemas de perguntas e respostas sobre seus próprios documentos. Diferente de modelos LLM genéricos, o RAG busca information no conteúdo indexado da empresa antes de gerar a resposta, garantindo precisão, atualidade e controle sobre os dados.

### Casos de Uso

- Chatbots de suporte ao cliente baseados em documentação interna
- Assistentes de pesquisa acadêmica e jurídica
- Sistemas de FAQ dinâmicos para portais corporativos
- Análise de contratos e documentos regulatórios
- Knowledge bases inteligentes com busca semântica

---

## Arquitetura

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

---

## Fluxo RAG

```
                    INGESTÃO                         BUSCA
                         
  Documento             Embedding                  Pergunta
      │                     │                         │
      ▼                     ▼                         ▼
  Chunking ──► Embeddings ──► Redis ──► Similarity ──► LLM
      │         (text→vec)   Store    (cosseno)      │
      ▼                                               ▼
  RabbitMQ                                          Resposta
  (evento async)                               (contextualizada)
```

1. **Ingestão**: Documento recebido via `POST /api/documents/ingest`
2. **Chunking**: Divisão em chunks com sobreposição configurável (tamanho/overlap)
3. **Embeddings**: Cada chunk convertido em vetor numérico (embedding)
4. **Armazenamento**: Documento, chunks e embeddings persistidos no Redis
5. **Evento**: DocumentEvent publicado no RabbitMQ para processamento assíncrono
6. **Busca**: Pergunta convertida em embedding → busca por similaridade de cosseno
7. **Montagem de Contexto**: Top-K chunks montados como contexto para o LLM
8. **Geração**: LLM gera resposta fundamentada APENAS no contexto recuperado

---

## Funcionalidades

- **Ingestão Inteligente** — Chunking com tamanho e sobreposição configuráveis
- **Busca Semântica** — Similaridade de cosseno sobre embeddings vetoriais
- **LLM Agnóstico** — Suporte a OpenAI, modelos locais (via interface)
- **Event-Driven** — RabbitMQ para processamento assíncrono de documentos
- **Redis Vector Store** — Armazenamento eficiente com busca por相似idade
- **Metadata Filtering** — Filtros por categoria, autor, fonte, etc.
- **Clean Architecture** — Troque de LLM, banco vetorial ou message broker sem alterar domínio
- **Testcontainers** — Testes de integração com RabbitMQ e Redis reais

---

## Stack Tecnológica

| Tecnologia | Versão | Propósito |
|------------|--------|-----------|
| Java | 21 | Records, Pattern Matching, Virtual Threads |
| Spring Boot | 3.3.5 | Web, Validation, AMQP, Redis, Actuator |
| RabbitMQ | 3.13 | Barramento de eventos assíncronos |
| Redis | 7.2 | Armazenamento de documentos, chunks, embeddings |
| Redis Stack | 7.2 | Busca vetorial (vector similarity search) |
| OpenAI API | - | Geração de embeddings e respostas LLM |
| Testcontainers | 1.19.8 | Testes de integração |
| Maven | 3.9+ | Build |
| Docker | Compose V2 | Infraestrutura |
| Prometheus | 2.53 | Métricas e monitoramento |
| OpenTelemetry | 1.37 | Distributed tracing |
| Zipkin | 3.4 | Trace visualization |
| Jaeger | 1.60 | Trace visualization (OTLP) |

---

## Pré-requisitos

- **JDK 21+**
- **Maven 3.9+**
- **Docker & Docker Compose** (RabbitMQ e Redis)
- **Chave da API OpenAI** (ou LLM de sua escolha)

---

## Início Rápido

```bash
# 1. Clone
git clone https://github.com/amaralphp/enterprise-rag-engine.git
cd enterprise-rag-engine

# 2. Configure as credenciais
cp .env.example .env
# Edite .env com sua OPENAI_API_KEY

# 3. Inicie dependências
docker compose up -d rabbitmq redis

# 4. Execute a aplicação
mvn clean spring-boot:run

# Acesse: http://localhost:8080
```

### Com Docker (stack completo)

```bash
docker compose up --build
```

---

## Documentação da API

### Ingestão de Documento

```http
POST /api/documents/ingest
Content-Type: application/json

{
  "content": "O coração humano possui quatro câmaras: átrio direito, ventrículo direito, átrio esquerdo e ventrículo esquerdo. O sangue desoxigenado chega ao átrio direito pelas veias cavas...",
  "metadata": {
    "source": "web",
    "author": "dr. silva",
    "category": "cardiologia"
  }
}
```

**Resposta (201):**

```json
{
  "documentId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "SUCCESS",
  "message": "Documento ingerido e indexado com sucesso",
  "chunks": 12,
  "timestamp": "2026-07-28T22:00:00Z"
}
```

### Busca Semântica

```http
POST /api/search
Content-Type: application/json

{
  "text": "Como funciona a circulação sanguínea?",
  "filters": { "category": "cardiologia" },
  "topK": 5
}
```

**Resposta (200):**

```json
{
  "answer": "Com base nos documentos indexados, a circulação sanguínea funciona da seguinte forma: o sangue desoxigenado chega ao átrio direito...",
  "results": [
    {
      "content": "O sangue desoxigenado chega ao átrio direito pelas veias cavas...",
      "score": 0.95,
      "chunkIndex": 2,
      "documentId": "550e8400-..."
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

```http
GET /api/health
Response: OK
```

---

## Estrutura do Projeto

```
src/main/java/com/enterpriserag/
├── domain/
│   ├── entity/
│   │   ├── Document.java        # Documento original
│   │   ├── Chunk.java           # Fragmento do documento
│   │   ├── Embedding.java       # Vetor numérico
│   │   ├── Query.java           # Consulta do usuário
│   │   └── SearchResult.java    # Resultado da busca
│   └── service/
│       ├── ChunkingService.java      # Divisão em chunks
│       ├── EmbeddingService.java     # Geração de embeddings
│       └── SimilarityService.java    # Similaridade de cosseno
├── application/
│   ├── port/
│   │   ├── input/               # Ports de entrada (use cases)
│   │   ├── output/              # Ports de saída (repositories)
│   │   └── event/               # Eventos de domínio
│   └── usecase/
│       ├── IngestDocumentService.java
│       └── SearchService.java
└── infrastructure/
    ├── adapter/
    │   ├── amqp/                # RabbitMQ (consumer, publisher, config)
    │   ├── persistence/         # Redis repositories
    │   ├── llm/                 # OpenAI, modelos locais
    │   └── rest/                # Controllers, DTOs, ExceptionHandler
    └── config/                  # AppConfig, beans
```

---

## Configuração

### Variáveis de Ambiente

| Variável | Default | Descrição |
|----------|---------|-----------|
| `RABBITMQ_HOST` | `localhost` | Host do RabbitMQ |
| `RABBITMQ_PORT` | `5672` | Porta do RabbitMQ |
| `REDIS_HOST` | `localhost` | Host do Redis |
| `REDIS_PORT` | `6379` | Porta do Redis |
| `OPENAI_API_KEY` | - | Chave da API OpenAI |

---

## Testes

```bash
# Todos os testes
mvn test

# Com verificação completa
mvn verify
```

---

## Monitoramento

| Endpoint | Descrição |
|----------|-----------|
| `GET /actuator/health` | Health check Spring Boot (Redis, RabbitMQ, Kafka) |
| `GET /actuator/info` | Informações da aplicação |
| `GET /actuator/metrics` | Métricas Micrometer |
| `GET /actuator/prometheus` | Métricas no formato Prometheus |

### Tracing Distribuído

Tracing via OpenTelemetry com exportação para Zipkin e Jaeger.

---

## Contribuição

1. Fork o projeto
2. Crie sua branch (`git checkout -b feature/nova-funcionalidade`)
3. Commit suas mudanças (`git commit -m 'Adiciona nova funcionalidade'`)
4. Push para a branch (`git push origin feature/nova-funcionalidade`)
5. Abra um Pull Request

---

## Licença

MIT
