# Roadmap de 6 Meses

> Proposta relativa, contada a partir da aprovacao do plano e da disponibilidade da equipe. Nao representa compromisso de prazo. Dependencias e criterios de conclusao estao em [Arquitetura e Próximos Passos](./arquitetura-e-proximos-passos.md); objetivo, métricas e gates do piloto estão em [Business Case e Plano de Piloto](./business-case-piloto.md).

| Período | Foco | Entregas propostas | Gate / critério de saída |
| --- | --- | --- | --- |
| Mês 1 | Descoberta e decisões | Confirmar equipe piloto; entrevistar usuários; mapear fluxo AS-IS real; estabelecer linha de base; fechar requisitos do MVP, privacidade, domínio/e-mail, critérios de sucesso e decisões técnicas necessárias | Sponsor e Product Owner aprovam escopo, equipe, métricas, dados permitidos e critérios de saída |
| Mês 2 | Fundação segura | Completar cadastro corporativo, política de senha e verificação de e-mail; definir autorização/isolamento da equipe; preparar testes Postman/SQL e controles de segredo | Fluxos de acesso e testes passam; revisão de segurança aprova os controles mínimos do piloto |
| Mês 3 | Reuniões e captura | Implementar criação/consulta de reuniões e participantes; upload controlado de transcrição; metadados, validação, estado e autorização | Testes comprovam que somente usuários autorizados acessam reuniões/transcrições; falhas são observáveis |
| Mês 4 | Processamento e rascunho | Implementar submissão idempotente, processamento assíncrono, integração de IA aprovada, saída estruturada e evidências; configurar limites e tratamento de falha | Casos de avaliação passam rubrica de qualidade; nenhum rascunho inválido é apresentado como ata aprovada |
| Mês 5 | Revisão e prontidão | Implementar revisão, correção, versionamento, aprovação e exportação autorizada; adicionar auditoria e telemetria; formar usuários e executar testes de ponta a ponta | Product Owner, equipe piloto, segurança/privacidade e operação aprovam prontidão e plano de suporte |
| Mês 6 | Piloto assistido e decisão | Executar piloto em uma única equipe; medir adoção, tempo, qualidade, custo, falhas e feedback; corrigir defeitos críticos; apresentar avaliação | Decidir formalmente expandir, estender, corrigir e repetir ou interromper; expansão não ocorre sem gates de qualidade e segurança |

## Premissas de planejamento

- O piloto começa após aprovação do escopo e disponibilidade dos responsáveis.
- A arquitetura de nuvem, e-mail e IA ainda requer validação; atrasos nessas decisões alteram o cronograma.
- A duração e volume do piloto devem ser definidos no primeiro mês com o sponsor; não há dados suficientes para fixar uma amostra agora.
- Capacidades de busca semântica, integrações corporativas adicionais e alta disponibilidade avançada ficam fora do caminho crítico do MVP, salvo decisão explícita.
- Se a equipe ou dependências não couberem no período, preservar os gates e rever prazo/escopo, não reduzir controles de segurança ou avaliação.

## Evolução após o piloto

A expansão para outras equipes é uma etapa posterior, condicionada ao gate do mês 6. Antes de cada nova equipe, validar onboarding, permissões e isolamento, suporte, capacidade, quotas/custos e requisitos específicos de dados.
