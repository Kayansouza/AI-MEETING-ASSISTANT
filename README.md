# Meeting Assistant

Projeto interno do ATA AI.

## Documentacao do produto

A documentacao do produto, incluindo requisitos, backlog, roadmap, regras de
negocio, historias e decisoes, esta em [docs/README.md](docs/README.md).
O plano de arquitetura e proximos passos esta em
[docs/arquitetura-e-proximos-passos.md](docs/arquitetura-e-proximos-passos.md).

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

- Java 25 LTS
- Maven 3.9+
- PostgreSQL 15+

## Run

Configure `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `VERIFICATION_CODE_PEPPER`
and `VERIFICATION_EMAIL_FROM` before starting the application. The SMTP server
must also be configured with `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME` and
`SMTP_PASSWORD`. `JWT_SECRET` and `VERIFICATION_CODE_PEPPER` must be separate,
Base64-encoded random keys of at least 32 decoded bytes. Never commit generated
secrets. The default database URL is
`jdbc:postgresql://localhost:5432/meeting_assistant`; override it with `DB_URL`
when needed. Flyway applies the database migrations at startup.

```shell
mvn spring-boot:run
```

## CI/CD

O workflow em `.github/workflows/ci-cd.yml` executa `mvn clean verify` em
pull requests, pushes e execuções manuais. Após sucesso na branch `main`, o
artefato é publicado automaticamente no Azure App Service do ambiente GitHub
`dev`, usando autenticação OIDC em vez de uma publish profile armazenada.

Para habilitar o deploy, configure no ambiente GitHub `dev` as variáveis
`AZURE_CLIENT_ID`, `AZURE_TENANT_ID`, `AZURE_SUBSCRIPTION_ID`,
`AZURE_RESOURCE_GROUP` e `AZURE_WEBAPP_NAME`. Configure uma credencial
federada para `repo:<OWNER>/<REPO>:environment:dev` e conceda à identidade
permissão de deploy somente no escopo necessário do App Service.

O App Service deve usar Linux e Java 25. Configure `DB_URL`, `DB_USERNAME`,
`DB_PASSWORD`, `JWT_SECRET`, `VERIFICATION_CODE_PEPPER`,
`VERIFICATION_EMAIL_FROM`, `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME` e
`SMTP_PASSWORD` nas configurações da aplicação; mantenha credenciais/segredos no
Azure Key Vault (preferencialmente por referências do App Service), não em
variáveis do workflow. O PostgreSQL deve aceitar conexões da aplicação com TLS
e regras de rede restritas. Este pipeline provisiona/deploya somente DEV; HML e
PROD devem usar ambientes GitHub separados, identidades OIDC e aprovações de
proteção antes de habilitar deploy.

## Authentication

- `POST /api/v1/auth/register` creates a `USER` account only.
- Registration returns `202 Accepted` in pending state and does not return
  tokens. The user must confirm the code sent by email before logging in.
- `POST /api/v1/auth/verification/confirm` confirms a current 6-digit code;
  `POST /api/v1/auth/verification/resend` requests a new code. A code is valid
  for 5 minutes, resend is available after 30 seconds, and account
  limits allow at most 5 attempts per challenge and 5 sends per hour.
- Verification codes are stored as HMAC-SHA256 using
  `VERIFICATION_CODE_PEPPER`; raw codes are not included in API responses or
  application logs.
- `POST /api/v1/auth/login` returns a short-lived JWT access token and a
  rotating opaque refresh token.
- `POST /api/v1/auth/refresh` rotates a refresh token. Reuse of a revoked token
  revokes its entire token family.
- `POST /api/v1/auth/logout` revokes the supplied refresh token.
- Send access tokens as `Authorization: Bearer <token>`.
- Registration and login accept only the exact `telefonica.com` domain
  (case-insensitive; aliases and subdomains are rejected).
- New passwords must contain at least 8 characters, including an uppercase
  letter, a lowercase letter, a number, and a non-whitespace special character.
  Passwords longer than 72 UTF-8 bytes are rejected; they are never truncated.
- Existing accounts are migrated to unverified, existing refresh sessions are
  revoked, and legacy access JWTs are rejected. Microsoft Entra ID is not part
  of the local verification flow.

The public registration endpoint cannot assign `ADMIN` or `MANAGER`. Provision
privileged accounts through a controlled administrative process. All other API
routes require authentication by default; `/api/v1/admin/**` requires `ADMIN`,
and `/api/v1/manager/**` allows `MANAGER` or `ADMIN`.

Use HTTPS in every non-local environment. Store refresh tokens securely on
clients, and rotate the JWT signing secret through a managed secret store.
