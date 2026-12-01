# Arquitetura e Próximos Passos

**Projeto:** ATA AI  
**Última revisão:** 26/11/2026  
**Status:** proposta para análise do Product Owner  
**Escopo:** documentar a arquitetura observada no repositório e ordenar o trabalho necessário para chegar ao fluxo principal do produto. Este documento não autoriza por si só decisões de produto, contratação de serviços ou implementação.

## Como ler este documento

- **Implementado** descreve comportamento encontrado no código ou em testes do repositório.
- **Proposto** descreve uma direção arquitetural ainda não confirmada ou construída.
- **Pendente de decisão** identifica uma escolha que deve ser validada antes de orientar desenvolvimento.
- Prioridades indicam ordem sugerida, não compromisso de prazo.

## Resumo executivo

O repositório contém um backend Spring Boot organizado como monólito modular. A capacidade funcional demonstrável concentra-se em identidade: cadastro, login, renovação e revogação de sessões, JWT e autorização por papel. Os contextos de organização, reuniões, atas e dashboard existem como estrutura de pacotes, mas ainda não demonstram casos de uso nem endpoints funcionais.

A arquitetura Azure, o processamento por fila, o armazenamento de transcrições e a integração com IA são propostas registradas em materiais existentes, não componentes confirmados como entregues. A sequência recomendada começa pelas decisões de produto e segurança que bloqueiam desenho confiável de tenant, transcrição e geração de atas.

## Arquitetura observada no repositório

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart TD
    subgraph CurrentClient["Consumidor"]
        CurrentCaller["Cliente HTTP"]
    end
    subgraph CurrentApp["Aplicacao Java"]
        CurrentWeb["Spring MVC API"]
        CurrentSecurity["Spring Security e JWT"]
        CurrentIdentity["Contexto de identidade"]
        CurrentOther["Pacotes de organizacao reuniao atas e dashboard"]
    end
    subgraph CurrentData["Persistencia configurada"]
        CurrentJpa["Spring Data JPA"]
        CurrentPg[("PostgreSQL")]
        CurrentFlyway["Flyway migrations"]
    end

    CurrentCaller -->|"HTTP"| CurrentWeb
    CurrentWeb -->|"autenticacao e autorizacao"| CurrentSecurity
    CurrentWeb -->|"operacoes de identidade"| CurrentIdentity
    CurrentIdentity -->|"persistencia"| CurrentJpa
    CurrentJpa -->|"SQL"| CurrentPg
    CurrentFlyway -->|"schema versioning"| CurrentPg
```

### Stack verificada

| Camada | Tecnologia | Versão ou situação | Evidência / propósito |
| --- | --- | --- | --- |
| Linguagem | Java | 25 LTS | Runtime e código do backend |
| Framework | Spring Boot | 3.5.16 | API REST, injeção e configuração |
| Segurança | Spring Security e OAuth2 Resource Server | Conforme dependências do projeto | JWT e autorização por papéis |
| Persistência | Spring Data JPA e Hibernate | Gerenciado pelo Spring Boot | Persistência do contexto de identidade |
| Banco de dados | PostgreSQL | Dependência e configuração; versão mínima documentada como 15 | Fonte de dados relacional |
| Migrações | Flyway | Dependência do projeto | Migração inicial de identidade |
| Testes | JUnit / Spring Boot Test / H2 | Configurados no projeto | Testes unitários e de integração |
| Sessão | JWT e refresh token opaco | Access token de 15 min; refresh token de 30 dias na configuração | Autenticação sem estado e rotação de refresh |

### O que está implementado

- `POST /api/v1/auth/register`, `login`, `refresh` e `logout`.
- Cadastro público limitado ao papel `USER`.
- Cadastro e login aceitam somente o domínio exato `telefonica.com`; regras de senha exigem complexidade mínima.
- Senhas acima de 72 bytes UTF-8 são rejeitadas, sem truncamento silencioso no cadastro ou login.
- Access token JWT e refresh token opaco rotativo; o hash do refresh token é persistido.
- Reutilização de refresh token revogado invalida sua família.
- Regras de acesso para rotas administrativas e gerenciais.
- Migração relacional de usuários e sessões de refresh.
- Testes automatizados existentes para serviço de autenticação e fluxo integrado.
- Workflow de CI configurado para executar `mvn clean verify` e fluxo de deploy DEV no Azure App Service via OIDC. A existência do workflow não comprova execução bem-sucedida nem deploy realizado.

### O que não foi confirmado como implementado

Não foram encontrados casos de uso ou endpoints funcionais para tenants, organizações, reuniões, participantes, upload de transcrições, fila, worker, geração de atas, revisão, aprovação, exportação, dashboard, busca ou auditoria de negócio. Os diretórios desses contextos são estrutura de projeto, não evidência de capacidade entregue.

O código atual ainda não contém integrações executáveis com Blob Storage, OpenAI ou Microsoft Entra ID. Esses três componentes fazem parte da direção informada para a Fase 1, mas sua implementação continua pendente. Service Bus e múltiplos workers pertencem à Fase 2; não fazem parte do MVP.

Não há evidência registrada neste repositório de deploy concluído no ambiente DEV ou em produção. O workflow apenas descreve um deploy para DEV condicionado à configuração do ambiente GitHub e Azure; HML e produção não estão configurados no workflow atual.

## Arquitetura da Fase 1 proposta para análise

O MVP deve permanecer em um único monólito modular Spring Boot, sem microserviços. O processamento de IA permanece dentro da aplicação nesta fase; o mecanismo de execução ainda precisa de definição técnica. O diagrama não representa componentes já implementados.

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart TD
    subgraph TargetUsers["Usuarios"]
        TargetClient["Cliente ATA AI"]
    end
    subgraph TargetRuntime["Fase 1 monolito modular"]
        TargetApi["API Spring Boot"]
        TargetProcessing["Processamento no mesmo monolito"]
        TargetAiPort["Porta para OpenAI"]
    end
    subgraph TargetPersistence["Persistencia da Fase 1"]
        TargetDb[("PostgreSQL")]
        TargetBlob[("Azure Blob Storage")]
    end
    subgraph TargetIdentity["Identidade da Fase 1"]
        TargetEntra["Microsoft Entra ID"]
    end
    subgraph TargetServices["IA externa"]
        TargetModel["OpenAI"]
    end

    TargetClient -->|"HTTPS e API"| TargetApi
    TargetEntra -->|"identidade corporativa"| TargetApi
    TargetApi -->|"dados de negocio"| TargetDb
    TargetApi -->|"upload autorizado"| TargetBlob
    TargetApi -->|"solicita processamento"| TargetProcessing
    TargetProcessing -->|"le transcricao"| TargetBlob
    TargetProcessing -->|"grava estado e resultado"| TargetDb
    TargetProcessing -->|"solicitacao validada"| TargetAiPort
    TargetAiPort -->|"geracao estruturada"| TargetModel
```

### Princípios recomendados

1. Na Fase 1, manter um único monólito modular; não criar microserviços.
2. Na Fase 1, limitar o acesso aos dados à única equipe piloto. Implementar isolamento ampliado entre equipes antes da expansão da Fase 2.
3. Não adicionar Service Bus ou múltiplos workers ao MVP; avaliar esses componentes na Fase 2.
4. Manter OpenAI atrás de uma porta da aplicação; validar schema, limites e evidências antes de persistir resultados.
5. Tratar texto de transcrição como dado não confiável e não incluí-lo em logs de aplicação.
6. Exigir revisão humana antes de considerar uma ata aprovada ou definitiva.
7. Proteger segredos e revisar privacidade/custos antes de habilitar serviços externos.

## Relações de componentes atuais

O diagrama mostra apenas os componentes de identidade presentes no código. Os próximos contextos estão deliberadamente excluídos desta visão porque ainda não têm fluxo implementado.

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart LR
    subgraph CurrentPresentation["Entrada HTTP"]
        cAuthController["AuthController"]
        cAuthDtos["DTOs de autenticacao"]
        cErrorHandlers["Tratamento de erros"]
    end
    subgraph CurrentApplication["Aplicacao e dominio"]
        cAuthService["AuthService"]
        cUserDomain["AccountUser e papel"]
        cRefreshDomain["RefreshSession"]
        cAuthPorts["Portas de persistencia e token"]
    end
    subgraph CurrentInfrastructure["Infraestrutura"]
        cSecurity["Spring Security e JWT"]
        cUserAdapter["Adaptador de usuario JPA"]
        cRefreshAdapter["Adaptador de sessao JPA"]
        cRepositories["Repositorios Spring Data"]
        cDatabase[("PostgreSQL")]
    end

    cAuthController -->|"valida e delega"| cAuthDtos
    cAuthController -->|"executa casos de uso"| cAuthService
    cAuthService -->|"aplica regras"| cUserDomain
    cAuthService -->|"rotaciona sessao"| cRefreshDomain
    cAuthService -->|"usa contratos"| cAuthPorts
    cAuthPorts -->|"implementado por"| cUserAdapter
    cAuthPorts -->|"implementado por"| cRefreshAdapter
    cUserAdapter -->|"consultas"| cRepositories
    cRefreshAdapter -->|"consultas e bloqueio"| cRepositories
    cRepositories -->|"SQL"| cDatabase
    cSecurity -.->|"protege rotas"| cAuthController
    cErrorHandlers -.->|"mapeia falhas HTTP"| cAuthController
```

### Inventário de componentes observados

| Componente | Camada | Tipo | Responsabilidade |
| --- | --- | --- | --- |
| `AuthController` | Entrada | Controller REST | Expor operações HTTP de autenticação |
| DTOs de autenticação | Entrada | Contratos HTTP | Validar e transportar pedidos e respostas |
| `GlobalExceptionHandler` e `ApiSecurityErrorHandler` | Transversal | Tratamento de erros | Mapear falhas para respostas HTTP |
| `AuthService` | Aplicação | Serviço de caso de uso | Registrar, autenticar, renovar e revogar sessões |
| `AccountUser`, `AccountRole`, `RefreshSession` | Domínio | Modelo de domínio | Regras de identidade, papéis e sessão |
| Portas de usuário, sessão e emissão de token | Aplicação | Interfaces de saída | Desacoplar casos de uso de infraestrutura |
| Adaptadores de persistência e repositórios JPA | Infraestrutura | Persistência | Ler e gravar usuários e sessões |
| Configuração de segurança e JWT | Infraestrutura | Configuração | Proteger API e validar/emitir tokens |
| PostgreSQL e migração Flyway | Infraestrutura | Banco e schema | Persistir identidade e refresh tokens |

## Próximos passos propostos

Os itens abaixo cobrem o caminho do estado atual até o fluxo principal do produto. Eles são etapas de trabalho detalhadas, não as quatro fases estratégicas do produto. O roadmap oficial está em [roadmap.md](./roadmap.md); a Fase 1 - MVP está em andamento. As dependências indicam a ordem lógica sugerida; trabalho de implementação só deve começar após as decisões de produto relevantes serem aprovadas.

### Etapa A - Decisões de produto e arquitetura

| ID | Prioridade | Próximo passo | Decisão ou resultado esperado | Bloqueia |
| --- | --- | --- | --- | --- |
| NXT-001 | P0 | Confirmar público e modelo de acesso | Confirmado: somente e-mail corporativo do domínio exato `telefonica.com` (ex.: `YamiSukehiro@telefonica.com`), senha com regra de complexidade e verificação por código antes do acesso. Ainda definir administração e ciclo de vida da conta | Identidade, tenant e UX |
| NXT-002 | P0 | Definir acesso da equipe piloto | Identificar membros autorizados, administrador e regras de acesso aos dados da única equipe; preparar requisitos de expansão interna para Fase 2 | Reuniões, dados e autorização |
| NXT-003 | P0 | Definir entrada de transcrição | Origem, formatos, idiomas, limites de tamanho/duração e tratamento de arquivos inválidos | Upload e processamento |
| NXT-004 | P0 | Definir política de dados | Consentimento, retenção, exclusão, região, acesso de operadores e uso de dados por provedores externos | Armazenamento e IA |
| NXT-005 | P0 | Definir conteúdo e qualidade da ata | Campos obrigatórios, decisões, riscos, ações, responsáveis, datas, evidência, confiança e regras para informação ausente | Schema da IA e revisão |
| NXT-006 | P0 | Definir revisão e publicação | Quem revisa/aprova, estados, permissões, comentários, versionamento e condições de exportação | Fluxo de atas |
| NXT-007 | P1 | Preparar stack tecnológica da Fase 1 | Confirmar ambientes, credenciais e configuração de Spring Boot, PostgreSQL, Blob Storage, OpenAI e Entra ID; Service Bus fica para Fase 2 | Desenho de infraestrutura |
| NXT-008 | P1 | Definir não funcionais do primeiro release | Disponibilidade, latência, volume, quotas, orçamento por tenant, objetivos de recuperação e alertas | Capacidade e operação |

### Etapa B - Fundamentos de identidade e segurança

| ID | Prioridade | Próximo passo | Critério de conclusão | Dependências |
| --- | --- | --- | --- | --- |
| NXT-009 | P0 | Formalizar autenticação e provisionamento | Cadastro corporativo, política de senha e verificação de e-mail alinhados com administração e identidade escolhida | NXT-001, NXT-007 |
| NXT-010 | P0 | Implementar autorização da equipe piloto | A identidade e a associação à equipe autorizam cada operação sobre reuniões, transcrições e atas | NXT-002 |
| NXT-011 | P0 | Testar acesso aos dados do piloto | Testes negativos comprovam que usuários não autorizados não acessam recursos da equipe; ampliar matriz cross-team antes da Fase 2 | NXT-010 |
| NXT-012 | P1 | Definir auditoria mínima e correlação | Registrar eventos necessários ao piloto sem conteúdo de transcrição; auditoria completa fica para Fase 2 | NXT-004, NXT-008 |
| NXT-033 | P0 | Fechar regras de verificação e e-mail | Definir formato do código, tentativas, limite de reenvio, efeito de novo código, armazenamento seguro, falhas de entrega, provedor de e-mail e caracteres especiais aceitos para senha | NXT-001, NXT-007 |
| NXT-034 | P0 | Implementar elegibilidade e verificação de conta | Cadastro aceita somente domínio exato `telefonica.com`, valida senha, envia e confirma código com validade de 5 min, reenvio após 30 s e bloqueio de acesso antes da confirmação | NXT-009, NXT-033 |
| NXT-035 | P0 | Validar cadastro e verificação via API e banco | Cenários Postman aprovados; SQL confirma estado de verificação e prazos sem revelar senha ou código | NXT-034 |
| NXT-036 | P0 | Limite máximo de senha | **Concluído no código:** rejeitar senhas acima de 72 bytes UTF-8 no cadastro e impedir comparação truncada no login; manter regressão automatizada | NXT-009 |
| NXT-037 | P0 | Definir transição das contas existentes | Decidir estado de usuários já cadastrados e validade ou revogação de sessões ativas ao exigir verificação | NXT-004, NXT-009 |

### Etapa C - Reuniões e captura de transcrições

| ID | Prioridade | Próximo passo | Critério de conclusão | Dependências |
| --- | --- | --- | --- | --- |
| NXT-013 | P0 | Especificar modelo e API de reunião | Contratos, participantes, validação, permissões e ciclo de vida aprovados | NXT-002, NXT-003 |
| NXT-014 | P0 | Implementar gestão de reuniões | Usuário autorizado cria e consulta reuniões apenas no próprio tenant | NXT-013 |
| NXT-015 | P0 | Especificar política e mecanismo de upload | Limites, autorização de curta duração, formatos, checksum, antivírus quando aplicável e retenção definidos | NXT-003, NXT-004, NXT-007 |
| NXT-016 | P0 | Implementar submissão de transcrição | Arquivo privado, metadados vinculados à reunião e tenant, validação e falhas explícitas | NXT-014, NXT-015 |
| NXT-017 | P0 | Definir estados e idempotência do processamento | Requisições repetidas não criam jobs duplicados; estados e transições são recuperáveis | NXT-008, NXT-016 |

### Etapa D - Geração assistida por IA

| ID | Prioridade | Próximo passo | Critério de conclusão | Dependências |
| --- | --- | --- | --- | --- |
| NXT-018 | P0 | Aprovar contrato de geração e avaliação | Schema de saída e conjunto de exemplos/avaliação correspondem a NXT-005 | NXT-005 |
| NXT-019 | P1 | Projetar processamento distribuído para Fase 2 | Definir Service Bus, outbox, múltiplos workers, idempotência e recuperação antes da escala interna; não bloquear o MVP com microserviços | NXT-007, NXT-017 |
| NXT-020 | P0 | Integrar provedor por porta de aplicação | Provedor/configuração aprovados; segredos protegidos; timeout e limites documentados | NXT-007, NXT-018 |
| NXT-021 | P0 | Validar resultados e evidências | Saída inválida não é publicada; cada item cita evidência ou fica sinalizado para revisão | NXT-018, NXT-020 |
| NXT-022 | P1 | Definir retry, dead-letter e replay | Erros transitórios têm retry limitado; falhas permanentes são visíveis e recuperáveis | NXT-019, NXT-020 |
| NXT-023 | P1 | Medir custo do piloto e planejar quotas SaaS | Medir custo por reunião na Fase 1; quotas por tenant e billing ficam para Fase 3 | NXT-008, NXT-020 |

### Etapa E - Revisão, aprovação e entrega

| ID | Prioridade | Próximo passo | Critério de conclusão | Dependências |
| --- | --- | --- | --- | --- |
| NXT-024 | P0 | Especificar estados da ata e revisão | Estados, transições, permissões, rejeição e reprocessamento aprovados | NXT-006 |
| NXT-025 | P0 | Expor estado e rascunho da ata | Somente membros autorizados do tenant consultam job, erros seguros e rascunho | NXT-011, NXT-021 |
| NXT-026 | P0 | Implementar edição e versionamento | Alterações criam versão rastreável; não sobrescrevem silenciosamente versões anteriores | NXT-024, NXT-025 |
| NXT-027 | P1 | Implementar aprovação e exportação | Aprovação autorizada e exportação respeitam tenant, retenção e auditoria | NXT-004, NXT-012, NXT-026 |

### Etapa F - Operação e evolução

| ID | Prioridade | Próximo passo | Critério de conclusão | Dependências |
| --- | --- | --- | --- | --- |
| NXT-028 | P1 | Definir telemetria operacional do MVP | Métricas e alertas para falhas, latência, processamento, custos e saúde do banco, sem dados sensíveis | NXT-008, NXT-020 |
| NXT-029 | P2 | Avaliar dashboards avançados | Dashboards complexos não fazem parte da Fase 1; definir necessidade em fase posterior | NXT-008, NXT-012 |
| NXT-030 | P2 | Avaliar busca vetorial na Fase 3 | `pgvector` somente na Fase 3, após caso de uso, controles de privacidade e custo aprovados | NXT-004, NXT-027 |
| NXT-031 | P2 | Avaliar exportação e retenção avançadas | Formatos, expiração, exclusão e requisitos regulatórios validados com usuários | NXT-004, NXT-027 |
| NXT-032 | P2 | Avaliar isolamento Enterprise | RLS obrigatório e banco dedicado por cliente pertencem à Fase 4 | NXT-002, NXT-008 |
| NXT-038 | P0 | Resolver integração Entra ID e autenticação atual | Definir se Entra ID substitui ou coexiste com login local, senha e confirmação de e-mail antes de construir o fluxo da Fase 1 | NXT-001, NXT-007 |

### Trabalho transversal obrigatório por entrega

Cada fase de implementação deve incluir contratos de API documentados, validação de entrada, autorização e isolamento por tenant, migrações revisadas, testes unitários e integrados do fluxo, tratamento explícito de erro, logs sem dados sensíveis e atualização dos requisitos e histórias. Para funcionalidades que processam transcrições ou IA, incluir também revisão de privacidade e avaliação de qualidade antes de habilitar para usuários.

## Pontos para análise e aprovação

1. O modelo atual de login local com JWT continua válido ou o projeto deve migrar para identidade corporativa?
2. Qual é a definição de tenant e um usuário poderá pertencer a mais de uma organização?
3. Quais formatos e origens de transcrição devem ser suportados no primeiro release?
4. Quem pode revisar e aprovar atas? A IA pode publicar algo sem revisão humana?
5. Quais requisitos de consentimento, retenção, exclusão, residência e privacidade se aplicam?
6. A arquitetura Azure e o provedor de IA descritos nos materiais existentes são decisões aprovadas ou apenas opções?
7. Quais metas de volume, latência, disponibilidade e orçamento devem orientar a primeira entrega?

## Referências do repositório

- Arquitetura alvo já documentada: [architecture-diagram.md](../.github/modernize/assessment/engines/facts/architecture-diagram.md).
- Requisitos oficiais: [requisitos.md](./requisitos.md).
- Backlog priorizado: [backlog.md](./backlog.md).
- Roadmap: [roadmap.md](./roadmap.md).
- Visão do produto: [produto.md](./produto.md).
- Histórias de usuário: [historias.md](./historias.md).
- Arquitetura focada nas novas regras de acesso: [arquitetura-novas-features-acesso.md](./arquitetura-novas-features-acesso.md).
