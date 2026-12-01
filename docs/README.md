# ATA AI - Documentacao Oficial do Produto

> Projeto interno. Esta pasta e a fonte oficial de requisitos, backlog, decisoes e roadmap.

Atualizado em: 01/12/2026

## Documentos

- [Visao do produto](./produto.md)
- [Business case e plano de piloto](./business-case-piloto.md)
- [Arquitetura e proximos passos para analise](./arquitetura-e-proximos-passos.md)
- [Status de desenvolvimento e entregas](./status-desenvolvimento.md)
- [Especificacao de implementacao REQ-AUTH-008](./especificacao-req-auth-008.md)
- [Especificacao de validacao REQ-AUTH-009](./especificacao-req-auth-009.md)
- [Evidencias de execucao REQ-AUTH-008](./qa/req-auth-008-execution-evidence.md)
- [Colecao Postman REQ-AUTH-009](./qa/req-auth-009.postman_collection.json)
- [Consultas SQL read-only REQ-AUTH-009](./qa/req-auth-009-queries.sql)
- [Relatorio REQ-AUTH-009](./qa/req-auth-009-report.md)
- [Arquitetura das novas funcionalidades de acesso](./arquitetura-novas-features-acesso.md)
- [Requisitos](./requisitos.md)
- [Análise e matriz de QA](./analise-qa.md)
- [Prompts de IA para atas](./prompts-ia.md)
- [Historias de usuario](./historias.md)
- [Backlog priorizado](./backlog.md)
- [Roadmap de 4 fases e cronograma de 6 meses da Fase 1](./roadmap.md)
- [Regras de negocio](./regras-de-negocio.md)
- [Decisoes do projeto](./decisoes.md)
- [Feedback e validacoes](./feedback.md)

## Estado atual

**Fase atual do produto: Fase 1 - MVP (em andamento).** O desenvolvimento atual entrega o fluxo basico de identidade e autenticacao. A Fase 1 visa um piloto com uma equipe; Blob Storage, OpenAI e Entra ID ainda precisam ser integrados. Os demais contextos estao previstos na arquitetura, mas ainda nao possuem endpoints ou casos de uso implementados. Consulte [Status de desenvolvimento e entregas](./status-desenvolvimento.md) para distinguir implementação no repositório de deploy confirmado.

| Capacidade | Estado |
| --- | --- |
| Registro, login e renovacao de sessao | Implementada |
| Verificacao de e-mail antes do acesso | Implementada no codigo; validacao automatizada e operacional pendente |
| Controle de papeis e rotas protegidas | Implementada |
| Organizacao e tenant | Planejada |
| Reunioes e participantes | Planejada |
| Transcricao e processamento por IA | Planejada |
| Atas, revisao e versionamento | Planejada |
| Dashboard | Planejada |
| Auditoria | Planejada |
| Busca semantica | Planejada |

## Criterio de atualizacao

Uma funcionalidade deve ser registrada como implementada somente quando houver:

1. requisitos ou historia vinculada;
2. implementacao funcional;
3. cobertura automatizada minima;
4. documentacao atualizada;
5. verificacao dos criterios de aceite.
