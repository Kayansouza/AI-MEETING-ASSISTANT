<<<<<<< HEAD
# Meeting Assistant

Projeto interno do ATA AI.

## Documentacao do produto

A documentacao oficial de requisitos, backlog, roadmap, regras de negocio,
historias e decisoes esta em [docs/README.md](docs/README.md).

Backend for a SaaS platform that automates corporate meeting minutes.

## Architecture

The application is organized as a modular monolith by business capability:

- `identity`: users, authentication, and authorization.
- `organization`: teams and team membership.
- `meeting`: meetings and participants.
- `minutes`: minutes, versions, decisions, action items, risks, and AI integration.
- `dashboard`: read-oriented summaries and metrics.
- `shared`: small, stable abstractions used across bounded contexts.
- `config`: application-wide configuration.

Each business context separates domain rules, application use cases, and inbound
or outbound adapters. The domain is kept independent from Spring, persistence,
and AI-provider implementations.

## Requirements

- Java 21
- Maven 3.9+
- PostgreSQL 15+

## Run

Configure `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET` before starting the
application. `JWT_SECRET` must be a Base64-encoded random key of at least 32
bytes; for example, generate one with `openssl rand -base64 32`. Never commit
the generated value. The default database URL is
`jdbc:postgresql://localhost:5432/meeting_assistant`; override it with `DB_URL`
when needed. Flyway applies the database migrations at startup.

```shell
mvn spring-boot:run
```

## Authentication

- `POST /api/v1/auth/register` creates a `USER` account only.
- `POST /api/v1/auth/login` returns a short-lived JWT access token and a
  rotating opaque refresh token.
- `POST /api/v1/auth/refresh` rotates a refresh token. Reuse of a revoked token
  revokes its entire token family.
- `POST /api/v1/auth/logout` revokes the supplied refresh token.
- Send access tokens as `Authorization: Bearer <token>`.

The public registration endpoint cannot assign `ADMIN` or `MANAGER`. Provision
privileged accounts through a controlled administrative process. All other API
routes require authentication by default; `/api/v1/admin/**` requires `ADMIN`,
and `/api/v1/manager/**` allows `MANAGER` or `ADMIN`.

Use HTTPS in every non-local environment. Store refresh tokens securely on
clients, and rotate the JWT signing secret through a managed secret store.
=======
# AI-MEETING-ASSISTANT
Backend em Java 21 e Spring Boot 3 para uma plataforma SaaS de automação de atas de reunião, com autenticação JWT e arquitetura preparada para PostgreSQL, Azure e integração com OpenAI via LangChain4j.
>>>>>>> 22d2a63341cf251feb4b1e15fb0936370b026bd7
