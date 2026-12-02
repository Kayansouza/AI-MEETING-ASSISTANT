# Roadmap do ATA AI

> **Fase atual: Fase 1 - MVP (em andamento).** As fases abaixo representam a direção de produto informada pelo Product Owner. O piloto da equipe unica deve ser executado e testado ate janeiro de 2027; o cronograma indicativo de seis meses fica subordinado a esse marco. O dia exato e a capacidade da equipe ainda precisam ser confirmados.

## Fase 1 - MVP

**Objetivo:** validar a automação de atas em um piloto com uma única equipe, preservando revisão humana e segurança básica.

**Tecnologias e componentes previstos:**

- Spring Boot.
- PostgreSQL.
- Azure Blob Storage.
- OpenAI.
- Microsoft Entra ID.

**Inclui no MVP:**

- Autenticação corporativa e controle de acesso para a equipe piloto.
- Cadastro e acompanhamento de reuniões.
- Upload privado de transcrições e armazenamento de metadados.
- Geração de rascunhos de atas com decisões, itens de ação e evidências.
- Revisão, correção, versionamento e aprovação humana.
- Exportação controlada de atas aprovadas, se o formato for aprovado para o piloto.
- Observabilidade mínima, tratamento de falhas e medição de qualidade/custo.

**Fora do escopo da Fase 1:**

- Busca vetorial.
- Dashboards complexos.
- Microserviços.
- Service Bus e múltiplos workers.
- Auditoria completa e notificações pelo Teams.
- Billing, planos e quotas SaaS.
- Redis, API Management e banco dedicado por cliente.
- RLS obrigatório e configuração de retenção por cliente.

**Situação:** em andamento. O backend atual contém identidade local com Spring Boot e PostgreSQL; Blob Storage, OpenAI e Entra ID ainda precisam ser integrados. A decisão de como Entra ID se relaciona com o login local, senha e verificação por e-mail também está pendente.

## Fase 2 - Escala interna

**Objetivo:** ampliar a solução para outras equipes da empresa depois que o piloto demonstrar segurança, qualidade e valor.

**Entregas previstas:**

- Azure Service Bus.
- Múltiplos workers de processamento.
- Auditoria completa.
- Notificações pelo Microsoft Teams.
- Preparação operacional para aumento de equipes e volume.

**Entrada:** gate de saída do piloto aprovado; testes de isolamento, suporte, capacidade, custo e qualidade aceitos.

## Fase 3 - Produto SaaS

**Objetivo:** preparar a plataforma para atender múltiplos clientes como produto.

**Entregas previstas:**

- `pgvector` para busca vetorial.
- Redis.
- API Management.
- Billing e planos.
- Quotas.
- Modelo de onboarding e operação comercial.

## Fase 4 - Enterprise

**Objetivo:** atender requisitos avançados de isolamento, governança e compliance corporativo.

**Entregas previstas:**

- RLS obrigatório.
- Banco dedicado por cliente quando aplicável.
- Azure OpenAI.
- Compliance com LGPD e processos de governança associados.
- Retenção configurável.

## Cronograma indicativo de seis meses para a Fase 1

Os meses contam a partir da aprovação do plano e da disponibilidade da equipe. Este cronograma permanece indicativo, mas nao altera o marco prioritario informado pelo Product Owner: executar e testar o fluxo principal do piloto ate janeiro de 2027.

| Período | Foco | Entregas propostas | Gate / critério de saída |
| --- | --- | --- | --- |
| Mês 1 | Descoberta e decisões | Confirmar equipe piloto; mapear fluxo AS-IS; estabelecer linha de base; fechar requisitos, privacidade, identidade e critérios de sucesso | Sponsor e Product Owner aprovam escopo, equipe, métricas e dados permitidos |
| Mês 2 | Fundação da Fase 1 | Completar autenticação corporativa com Entra ID segundo o desenho aprovado; fechar acesso da equipe piloto; preparar banco, Blob Storage e validações | Login e autorização aprovados; revisão de segurança aceita controles mínimos |
| Mês 3 | Reuniões e captura | Criar/consultar reuniões; implementar upload privado de transcrições, metadados e estados | Testes comprovam acesso autorizado e tratamento observável de falhas |
| Mês 4 | Geração com OpenAI | Integrar OpenAI; gerar rascunho estruturado com evidências; validar resultados e limites de custo | Casos de avaliação passam a rubrica; resultado não validado não é apresentado como ata |
| Mês 5 | Revisão e prontidão | Implementar revisão, correção, versões, aprovação e exportação acordada; instrumentar telemetria e suporte | Product Owner, equipe piloto, segurança/privacidade e operação aprovam prontidão |
| Marco do Product Owner - janeiro de 2027 | Piloto e teste do fluxo principal | Executar com uma equipe o fluxo de transcricao, geracao, revisao humana e aprovacao; registrar cenarios, resultados, evidencias e falhas | Gate de QA atendido ou excecoes formalmente aprovadas pelos responsaveis de produto e seguranca; resultado do gate documentado |
| Mês 6 | Avaliação e decisão de expansão | Consolidar métricas, qualidade, custo, falhas e feedback do piloto | Decidir expandir para Fase 2, estender/corrigir o piloto ou interromper |

## Regras de transição

- Não iniciar a expansão interna da Fase 2 sem avaliar os gates do piloto.
- Não antecipar componentes de fases posteriores sem aprovação explícita e justificativa de produto.
- O marco de janeiro cobre o fluxo principal de transcricao enviada, geracao, revisao e aprovacao; a reuniao individual com automacao ativa durante a sessao (REQ-MEETING-003) continua fora desse escopo minimo.
- Se prazo ou capacidade forem insuficientes, renegociar cronograma/escopo; não remover revisão humana, controles mínimos de acesso ou avaliação de privacidade.
- A arquitetura geral e a lista detalhada de tarefas estão em [Arquitetura e Próximos Passos](./arquitetura-e-proximos-passos.md); critérios do piloto estão em [Business Case e Plano de Piloto](./business-case-piloto.md).
