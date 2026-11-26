# ATA AI - Documentacao Oficial do Produto

> Projeto interno. Esta pasta e a fonte oficial de requisitos, backlog, decisoes e roadmap.

Atualizado em: 26/11/2026

## Documentos

- [Visao do produto](./produto.md)
- [Business case e plano de piloto](./business-case-piloto.md)
- [Arquitetura e proximos passos para analise](./arquitetura-e-proximos-passos.md)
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

**Fase atual do produto: Fase 1 - MVP (em andamento).** O desenvolvimento atual entrega o fluxo basico de identidade e autenticacao. A Fase 1 visa um piloto com uma equipe; Blob Storage, OpenAI e Entra ID ainda precisam ser integrados. Os demais contextos estao previstos na arquitetura, mas ainda nao possuem endpoints ou casos de uso implementados.

| Capacidade | Estado |
| --- | --- |
| Registro, login e renovacao de sessao | Implementada |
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
