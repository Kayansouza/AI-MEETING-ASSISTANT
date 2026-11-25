# Backlog Priorizado

## Convencao

- P0: bloqueia entrega segura ou capacidade central.
- P1: necessario para operacao confiavel.
- P2: melhora e escala.

## P0 - Entrega central

| ID | Item | Estado | Proxima tarefa |
| --- | --- | --- | --- |
| BL-001 | Governanca de tenant | Nao iniciado | Definir modelo de tenant, claims e isolamento |
| BL-002 | Reunioes e participantes | Nao iniciado | Definir contratos e casos de uso |
| BL-003 | Upload seguro de transcricao | Nao iniciado | Definir limite, formato, armazenamento e auditoria |
| BL-004 | Processamento assincrono por IA | Nao iniciado | Definir contrato, fila, outbox e estados |
| BL-005 | Validacao estruturada da resposta da IA | Nao iniciado | Definir schema e limites de confiabilidade |
| BL-006 | Revisao e versionamento de atas | Nao iniciado | Definir entidade, transicoes e criterios de aprovacao |

## P1 - Operacao e seguranca

| ID | Item | Estado | Proxima tarefa |
| --- | --- | --- | --- |
| BL-007 | Auditoria de eventos sensiveis | Nao iniciado | Catalogar eventos e campos obrigatorios |
| BL-008 | Observabilidade e rastreabilidade | Parcial | Definir correlation ID, logs, metricas e alertas |
| BL-009 | Gestao de quotas e custos de IA | Nao iniciado | Definir limites por tenant e modelo |
| BL-010 | Recuperacao de processamentos falhos | Nao iniciado | Definir retry, dead-letter e replay manual |
| BL-011 | Dashboard operacional | Nao iniciado | Definir indicadores do primeiro release |

## P2 - Evolucao

| ID | Item | Estado | Proxima tarefa |
| --- | --- | --- | --- |
| BL-012 | Busca textual e semantica | Nao iniciado | Validar necessidade e privacidade |
| BL-013 | Isolamento dedicado por cliente regulado | Nao iniciado | Avaliar custo e regras de residencia |
| BL-014 | Exportacao avancada | Nao iniciado | Definir formatos e templates |

## Entregue

| ID | Item | Evidencia |
| --- | --- | --- |
| BL-AUTH-001 | Cadastro, login, refresh, logout e controle de papeis | Endpoints autenticacao e testes unitarios/integrados |
