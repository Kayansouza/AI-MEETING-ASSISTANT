# Decisoes do Projeto

## DEC-001 - Arquitetura modular

Status: Aceita.

O produto sera iniciado como monolito modular por contexto de negocio. O deploy podera separar API e worker usando a mesma base de codigo.

Consequencia:

- Limites atuais devem ser respeitados mesmo dentro de um unico processo.
- Extracao de contexto dependera de escala, propriedade ou necessidade operacional.

## DEC-002 - Java e Spring como plataforma

Status: Aceita.

Baseline atual:

- Java 21 LTS.
- Spring Boot 3.4.4.
- Maven 3.9 ou superior.
- PostgreSQL 15 ou superior.

Revalidar para upgrades futuros antes de registrar uma nova versao de plataforma.

## DEC-003 - Arquitetura limpa

Status: Aceita.

Domain depende apenas das regras internas. Application depende de portas. Adapters implementam entrada e saida de infraestrutura.

## DEC-004 - PostgreSQL como fonte de verdade

Status: Aceita.

Dados transacionais sao persistidos no PostgreSQL. Arquivos extensos ficam em armazenamento objeto privado.

## DEC-005 - Azure para infraestrutura alvo

Status: Proposta arquitetural.

Container Apps, PostgreSQL Flexible Server, Blob Storage, Service Bus, Key Vault e Application Insights compoem o desenho operacional previsto.

Os itens externos nao devem ser considerados implementados apenas por aparecerem nesta decisao.

## DEC-006 - Refresh token rotativo

Status: Implementada.

Sessoes usam refresh token opaco com hash persistido. A reutilizacao revoga a familia.

## DEC-007 - IA como port nao confiavel

Status: Aceita.

A integracao com modelo sera abstraida por uma porta da aplicacao. Respostas serao validadas antes da persistencia e nao serao aprovadas automaticamente.
