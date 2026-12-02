# Backlog Priorizado

> Os itens detalhados e suas dependências estão em [Arquitetura e Próximos Passos](./arquitetura-e-proximos-passos.md). As prioridades abaixo orientam o planejamento; direções expressamente informadas pelo Product Owner, como o marco de janeiro, estão registradas em [decisoes.md](./decisoes.md).
>
> O desenho focado somente nas novas funcionalidades de acesso está em [Arquitetura das Novas Funcionalidades de Acesso](./arquitetura-novas-features-acesso.md).
>
> O escopo e as entregas do piloto de uma equipe estão em [Business Case e Plano de Piloto](./business-case-piloto.md).
>
> Matriz de cenários, estado da validação e riscos de qualidade: [Análise de QA](./analise-qa.md). O relatório não reexecutou testes; os resultados em `target` são evidências preexistentes.

## Convencao

- P0: bloqueia entrega segura ou capacidade central.
- P1: necessario para operacao confiavel.
- P2: melhora e escala.

## P0 - Entrega central

| ID | Item | Estado | Proxima tarefa |
| --- | --- | --- | --- |
| BL-AUTH-002 | Exigencia de e-mail corporativo e politica de senha | Concluido | Cadastro/login restritos ao dominio exato `telefonica.com`; senha validada sem truncamento |
| BL-AUTH-003 | Verificacao de e-mail antes do acesso | Implementacao no repositorio; validacao pendente | Executar testes automatizados e verificar migracao/locking em PostgreSQL; Entra ID permanece fora deste escopo |
| BL-AUTH-004 | Teste de cadastro e verificacao | Planejado pelo Product Owner | Executar pessoalmente os cenarios Postman/SQL de REQ-AUTH-009 na maquina local, sem consultar segredos |
| BL-AUTH-005 | Limite maximo de senha compatível com BCrypt | Concluido | Rejeitar acima de 72 bytes UTF-8 no cadastro e impedir comparacao truncada no login |
| BL-001 | Autorizacao da equipe piloto | Nao iniciado | Restringir reuniões e transcrições aos membros autorizados da única equipe piloto; validar antes do uso |
| BL-AUTH-006 | Integrar Microsoft Entra ID | Nao iniciado | Resolver DEC-017 e NXT-038; integrar login corporativo mantendo regras de domínio e acesso aprovadas |
| BL-002 | Reunioes e participantes | Nao iniciado | Definir contratos e casos de uso |
| BL-003 | Upload seguro de transcricao no Blob Storage | Nao iniciado | Definir limite e formato; armazenar objeto privado com metadados e autorização |
| BL-004 | Geracao de rascunho com OpenAI no MVP | Nao iniciado | Definir contrato e validação; processar sem microserviços, Service Bus ou múltiplos workers |
| BL-005 | Validacao estruturada da resposta da IA | Nao iniciado | Definir schema e limites de confiabilidade |
| BL-006 | Revisao e versionamento de atas | Nao iniciado | Definir entidade, transicoes e criterios de aprovacao |
| BL-020 | Capturar e analisar reuniao individual com automacao ativa | Requisito informado; especificacao pendente | Definir fonte e controle de captura, estados da sessao, anotacoes, detalhamento final, falhas e controles de privacidade para REQ-MEETING-003 |
| BL-021 | Acesso gerencial no tenant e distribuicao de atas | Requisito informado; detalhamento pendente | Aprovar matriz de cargos para papeis/permissoes, escopo dos destinatarios, canal e regra para rascunhos; depois implementar acesso restrito ao tenant e registro append-only de cada envio para REQ-MINUTES-005 |
| BL-QA-001 | Cobrir desativacao e alteracao de papel com JWT ja emitido | Aguardando decisao | Definir janela de revogacao e testar token preexistente apos desativacao/rebaixamento |
| BL-QA-002 | Testar concorrencia de refresh em PostgreSQL | Nao iniciado | Cobrir duas renovacoes simultaneas, replay da familia, locks, deadlocks e tokens descendentes |
| BL-QA-003 | Adicionar integracao automatizada com PostgreSQL real | Nao iniciado | Executar migracoes e testes de concorrencia/locking em PostgreSQL no CI ou Testcontainers |
| BL-PILOT-001 | Definir equipe piloto e linha de base | Aguardando definicao | Selecionar equipe, volume/período de amostra, medir fluxo AS-IS e aprovar métricas |
| BL-PILOT-002 | Implementar fluxo fim a fim para piloto | Nao iniciado | Reuniao, upload, processamento, rascunho, revisao, aprovacao e exportacao controlada |
| BL-PILOT-003 | Preparar operacao assistida do piloto | Nao iniciado | Definir suporte, monitoramento, treinamento, feedback e contingencia |
| BL-PILOT-004 | Avaliar gate de expansao | Nao iniciado | Apos BL-PILOT-006, comparar resultados com metas e deliberar expandir, corrigir, estender ou parar; nao expandir sem gate aprovado |
| BL-PILOT-005 | Validar reuniao individual com automacao ativa localmente | Planejado pelo Product Owner | Depois de BL-020 implementado, o Product Owner inicia uma reuniao sozinho, ativa a automacao durante a sessao e revisa as anotacoes/detalhamento; registrar falhas e feedback sem afirmar teste concluido antes da execucao |
| BL-PILOT-006 | Executar e testar o piloto ate janeiro de 2027 | Prazo informado pelo Product Owner; nao iniciado | Depende de BL-PILOT-001 a BL-PILOT-003, capacidades P0 do fluxo principal e BL-QA-005. Executar transcricao, geracao, revisao e aprovacao; registrar ambiente, cenarios, evidencias/resultados e decisao do gate. Dia exato pendente; REQ-MEETING-003 fica fora do escopo minimo |

## P1 - Operacao e seguranca

| ID | Item | Estado | Proxima tarefa |
| --- | --- | --- | --- |
| BL-007 | Auditoria completa | Planejado para Fase 2 | Catalogar eventos e campos obrigatorios; manter apenas trilha operacional mínima no MVP |
| BL-008 | Observabilidade e rastreabilidade | Parcial | Definir correlation ID, logs, metricas e alertas |
| BL-009 | Gestao de quotas e custos de IA | Nao iniciado | Definir limites por tenant e modelo |
| BL-010 | Recuperacao de processamentos falhos | Nao iniciado | Definir retry, dead-letter e replay manual |
| BL-011 | Dashboard operacional | Planejado após MVP | Definir necessidade e indicadores; dashboards complexos fora da Fase 1 |
| BL-015 | Escalar para multiplas equipes internas | Planejado para Fase 2 | Implementar associação e isolamento entre equipes antes de ampliar acesso além do piloto |
| BL-018 | Adicionar Service Bus e multiplos workers | Planejado para Fase 2 | Substituir ou complementar processamento do monolito quando a escala interna for aprovada |
| BL-019 | Notificacoes por Microsoft Teams | Planejado para Fase 2 | Definir eventos, destinatarios e preferencias para notificacoes internas |
| BL-QA-004 | Definir e testar limites contra abuso nos endpoints publicos | Aguardando decisao | Aprovar limites para cadastro, login, refresh e envio de codigo; validar brute force, rajadas e respostas sem enumeracao |
| BL-QA-005 | Aplicar gate de regressao de QA ao piloto | Nao iniciado | Rastrear criterios da matriz, resultados por ambiente, skips, evidencias e aprovacao de seguranca antes do release |

## P2 - Evolucao

| ID | Item | Estado | Proxima tarefa |
| --- | --- | --- | --- |
| BL-012 | Busca vetorial com pgvector | Planejado para Fase 3 | Validar necessidade, privacidade e custo; sem busca vetorial nas Fases 1 e 2 |
| BL-013 | Isolamento dedicado por cliente regulado | Planejado para Fase 4 | Avaliar custo e regras de residencia |
| BL-014 | Exportacao avancada | Nao iniciado | Definir formatos e templates |
| BL-016 | Redis, API Management, billing, planos e quotas SaaS | Planejado para Fase 3 | Detalhar apenas quando iniciar a evolução para Produto SaaS |
| BL-017 | RLS, Azure OpenAI e retenção configurável | Planejado para Fase 4 | Definir requisitos enterprise, LGPD e isolamento dedicado |

## Entregue

| ID | Item | Evidencia |
| --- | --- | --- |
| BL-AUTH-001 | Fluxo atual de cadastro, login, refresh, logout e controle de papeis | Endpoints e testes existentes. Elegibilidade de domínio e senha estão separados em BL-AUTH-002/005; confirmação de e-mail continua pendente em BL-AUTH-003 |

## Próximos passos consolidados

| Faixa | Itens relacionados | Estado |
| --- | --- | --- |
| Fase 1 - MVP | BL-AUTH-003, BL-AUTH-004, BL-AUTH-006, BL-001 a BL-006, BL-020 a BL-021, BL-QA-001 a BL-QA-005, BL-PILOT-001 a BL-PILOT-006 | Em andamento; piloto da equipe unica deve ser executado e testado ate janeiro de 2027 |
| Fase 2 - Escala interna | BL-015, BL-007, BL-010, BL-018, BL-019 | Futuro; Service Bus, múltiplos workers, auditoria completa e Teams |
| Fase 3 - Produto SaaS | BL-012, BL-016, BL-009 | Futuro; pgvector, Redis, API Management, billing, planos e quotas |
| Fase 4 - Enterprise | BL-013, BL-017 | Futuro; RLS, banco dedicado, Azure OpenAI, LGPD e retenção configurável |
| Decisões de produto e arquitetura | NXT-001 a NXT-008 | Aguardando análise |
| Identidade, tenant e segurança | NXT-009 a NXT-012 e NXT-033 a NXT-037 | Decisoes locais de verificacao registradas; validacao automatizada e operacional pendente; Entra ID ainda sujeito a DEC-017 |
| Reuniões e transcrições | NXT-013 a NXT-017 | Planejado |
| Geração por IA | NXT-018 a NXT-023 | Planejado |
| Revisão, aprovação e exportação | NXT-024 a NXT-027 | Planejado |
| Operação e evolução | NXT-028 a NXT-032 | Planejado |
| Preparação e avaliação do piloto | BL-PILOT-001 a BL-PILOT-006 | Marco de janeiro de 2027 para testar o fluxo principal; validacao local de reuniao individual continua separada em BL-PILOT-005 |
