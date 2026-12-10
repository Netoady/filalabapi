# fila-lab-api

API enxuta em Java com Spring Boot criada para testar processamento assíncrono com fila de mensagens (**RabbitMQ**), cache (**Redis**) e persistência relacional (**PostgreSQL**) em ambiente containerizado via Docker Compose.

## Stack e Tecnologias

- **Java** e **Spring Boot** (Spring Web / WebMVC, Spring Data JPA, Spring Data Redis, Spring for RabbitMQ)
- **PostgreSQL** (`postgres:17`)
- **Redis** (`redis:7-alpine`)
- **RabbitMQ** (`rabbitmq:3.13-management-alpine`)
- **Docker** e **Docker Compose**

## Arquitetura do Projeto

Organizado em `src/main/java/com/filalab/filalabapi`:

- `controller`: `RequisicaoController` (endpoints REST em `/requisicoes`)
- `dto`: `CriarRequisicaoDTO` e `RequisicaoResponseDTO`
- `service`: `RequisicaoService` (regras de criação, processamento, resumo e cache no Redis)
- `messaging`: `RequisicaoProdutor` e `RequisicaoConsumidor` (publicação e consumo da fila com `@RabbitListener`)
- `model`: `Requisicao` e `StatusRequisicao` (`PENDENTE` / `PROCESSADO`)
- `repository`: `RequisicaoRepository` (consultas JPA / PostgreSQL)
- `config`: `RabbitMqConfig` (e configurações auxiliares)

## Como Rodar Localmente com Docker

1. **Crie o arquivo `.env` a partir do `.env.example`:**
   ```bash
   cp .env.example .env
   ```

2. **Suba a infraestrutura e a aplicação:**

  ```bash
  docker compose up -d --build
  ```

3. **Acompanhe os logs da API:**

  ```bash
  docker compose logs -f api
  ```

## Portas Utilizadas (Host -> Container)
- **API**: 8081:8080

- **PostgreSQL**: 5433:5432

- **Redis**: 6379:6379

- **RabbitMQ (AMQP)**: 5672:5672

- **RabbitMQ (Painel Web)**: 15672:15672 (guest / guest)

## Endpoints Principais:
- **POST** http://localhost:8081/requisicoes?quantidade=20 — Cria requisições (PENDENTE), publica na fila do RabbitMQ e retorna 202 Accepted (aceita corpo JSON opcional com descricao e quantidade).

- **GET** http://localhost:8081/requisicoes — Lista as requisições recentes e seus status (PENDENTE ou PROCESSADO).

- **GET** http://localhost:8081/requisicoes/resumo — Retorna o resumo de totais usando cache no Redis (REDIS_CACHE) com fallback para o PostgreSQL (POSTGRESQL).
## Consulta e limpeza independente dos armazenamentos

- `GET /requisicoes` consulta as requisições no PostgreSQL.
- `GET /requisicoes/redis` consulta as cópias demonstrativas no Redis, sem fallback para o PostgreSQL.
- `DELETE /requisicoes/cache` remove as cópias das requisições e o resumo em cache do Redis.
- `DELETE /requisicoes` remove as requisições do PostgreSQL e invalida somente o resumo Redis; as cópias demonstrativas permanecem no Redis.

As cópias de demonstração no Redis não possuem TTL. O resumo continua com TTL configurável por `REDIS_CACHE_TTL_SECONDS` (15 segundos por padrão). O PostgreSQL continua sendo a fonte oficial e o Redis é uma cópia independente para demonstração.
