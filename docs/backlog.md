# Backlog Priorizado

> Os itens detalhados e suas dependências estão em [Arquitetura e Próximos Passos](./arquitetura-e-proximos-passos.md). As prioridades abaixo são propostas para análise; não representam aprovação de escopo.
>
> O desenho focado somente nas novas funcionalidades de acesso está em [Arquitetura das Novas Funcionalidades de Acesso](./arquitetura-novas-features-acesso.md).
>
> O escopo e as entregas do piloto de uma equipe estão em [Business Case e Plano de Piloto](./business-case-piloto.md).

## Convencao

- P0: bloqueia entrega segura ou capacidade central.
- P1: necessario para operacao confiavel.
- P2: melhora e escala.

## P0 - Entrega central

| ID | Item | Estado | Proxima tarefa |
| --- | --- | --- | --- |
| BL-AUTH-002 | Restricao de dominio corporativo e politica de senha | Nao iniciado | Exigir `@telefonica` e senha com minimo 8 caracteres, maiuscula, minuscula, numero e caractere especial |
| BL-AUTH-003 | Verificacao de e-mail antes do acesso | Nao iniciado | Definir pendencias do codigo e implementar envio, expiracao de 5 min, reenvio apos 30 s e confirmacao |
| BL-AUTH-004 | Teste de cadastro e verificacao | Nao iniciado | Validar cenarios da API com Postman e estado persistido via SQL sem consultar segredos |
| BL-AUTH-005 | Limite maximo de senha compatível com BCrypt | Aguardando decisao | Definir tratamento para senhas acima de 72 bytes sem truncamento silencioso |
| BL-001 | Governanca de tenant | Nao iniciado | Definir modelo de tenant, claims e isolamento |
| BL-002 | Reunioes e participantes | Nao iniciado | Definir contratos e casos de uso |
| BL-003 | Upload seguro de transcricao | Nao iniciado | Definir limite, formato, armazenamento e auditoria |
| BL-004 | Processamento assincrono por IA | Nao iniciado | Definir contrato, fila, outbox e estados |
| BL-005 | Validacao estruturada da resposta da IA | Nao iniciado | Definir schema e limites de confiabilidade |
| BL-006 | Revisao e versionamento de atas | Nao iniciado | Definir entidade, transicoes e criterios de aprovacao |
| BL-PILOT-001 | Definir equipe piloto e linha de base | Aguardando definicao | Selecionar equipe, volume/período de amostra, medir fluxo AS-IS e aprovar métricas |
| BL-PILOT-002 | Implementar fluxo fim a fim para piloto | Nao iniciado | Reuniao, upload, processamento, rascunho, revisao, aprovacao e exportacao controlada |
| BL-PILOT-003 | Preparar operacao assistida do piloto | Nao iniciado | Definir suporte, monitoramento, treinamento, feedback e contingencia |
| BL-PILOT-004 | Avaliar gate de expansao | Nao iniciado | Comparar resultados com metas e deliberar expandir, corrigir, estender ou parar |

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
| BL-AUTH-001 | Fluxo atual de cadastro, login, refresh, logout e controle de papeis | Endpoints autenticacao e testes existentes; ainda sem restricao de dominio ou verificacao de e-mail |

## Próximos passos consolidados

| Faixa | Itens relacionados | Estado |
| --- | --- | --- |
| Decisões de produto e arquitetura | NXT-001 a NXT-008 | Aguardando análise |
| Identidade, tenant e segurança | NXT-009 a NXT-012 e NXT-033 a NXT-037 | Cadastro/verificação detalhados; implementação e decisões pendentes |
| Reuniões e transcrições | NXT-013 a NXT-017 | Planejado |
| Geração por IA | NXT-018 a NXT-023 | Planejado |
| Revisão, aprovação e exportação | NXT-024 a NXT-027 | Planejado |
| Operação e evolução | NXT-028 a NXT-032 | Planejado |
| Preparação e avaliação do piloto | BL-PILOT-001 a BL-PILOT-004 | Proposto; sujeito a aprovação |
