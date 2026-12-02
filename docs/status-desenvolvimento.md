# Status de desenvolvimento e entregas

**Projeto:** ATA AI
**Revisado em:** 02/12/2026
**Fase do produto:** Fase 1 - MVP, em andamento
**Fonte:** estado do repositório na branch `main`, documentação do produto e registros disponíveis das sessões dos agentes.

> **Importante:** “implementado no repositório” não significa “publicado em produção”. Não foi encontrada evidência de deploy concluído em DEV, HML ou produção. O workflow existente configura somente um caminho de deploy para DEV, condicionado a configurações e credenciais externas.

## Resumo executivo

O que está funcional no código concentra-se em identidade/autenticação. Há regras de e-mail corporativo e senha, rotação de refresh token e testes automatizados correspondentes. A atualização para Java 25/Spring Boot 3.5.16 e o workflow de CI/deploy DEV também estão no repositório.

Reuniões, upload de transcrições, geração de atas com OpenAI, revisão e publicação não foram confirmados como implementados. O fluxo local de verificação de e-mail está no repositório, mas seus testes e validação em PostgreSQL/QA ainda não foram executados nesta sessão; veja as [evidências REQ-AUTH-008](./qa/req-auth-008-execution-evidence.md). Microsoft Entra ID continua pendente e fora do escopo desta entrega. O projeto ainda não tem evidência documental suficiente para afirmar que algum card está em produção.

O Product Owner informou que executará pessoalmente os testes de REQ-AUTH-009 na máquina local. Também definiu como cenário futuro de validação iniciar uma reunião individual com a automação ativa, revisar as anotações e o detalhamento ao final; esse teste depende da implementação de REQ-MEETING-003 e ainda não foi realizado.

O Product Owner definiu como prazo que o piloto da Fase 1 esteja executado e testado até janeiro de 2027. O escopo mínimo do marco é o fluxo principal de envio de transcrição, geração, revisão humana e aprovação; reunião individual com automação ativa fica fora deste marco. O piloto não está confirmado como executado, e o dia exato, ambiente e amostra mínima ainda precisam ser definidos.

## Trabalho iniciado pelos agentes

| Frente | Trabalho/evidência | Situação atual |
| --- | --- | --- |
| QA | A matriz de testes e riscos foi registrada em [analise-qa.md](./analise-qa.md). A análise separa o fluxo de identidade existente dos módulos futuros. | Entrega documental concluída. A sessão informou que não reexecutou os testes; os 11 resultados citados eram relatórios preexistentes. |
| IA generativa | Templates de prompts, orientação anti-alucinação e formatos de saída foram registrados em [prompts-ia.md](./prompts-ia.md). | Documentação criada; não há pipeline de IA, chamada OpenAI nem RAG implementado no código. Busca vetorial/RAG não faz parte da Fase 1. |
| DevOps | O workflow [ci-cd.yml](../.github/workflows/ci-cd.yml) executa build/teste e prevê deploy no Azure App Service do ambiente `dev` via OIDC. Os pré-requisitos estão no [README.md](../README.md). | Configuração versionada. Execução bem-sucedida, variáveis/identidade Azure e deploy efetivo não foram confirmados. O workflow não configura HML ou produção. |
| Atualização de plataforma | O projeto foi atualizado para Java 25 LTS e Spring Boot 3.5.16; `pom.xml`, CI e referências documentais estão alinhados. | Alteração registrada no commit `86acb42` em 01/12/2026. Não foi localizada evidência de build/teste executado após a atualização nesta revisão. |
| Identidade e autenticação | Cadastro pendente, confirmacao por codigo, reenvio limitado, bloqueios de login/refresh/JWT e migracao de contas existentes foram adicionados ao repositorio. | Implementacao local presente; compilacao/testes e PostgreSQL real nao foram validados nesta sessao. Entra ID continua fora do escopo. |

## Cards implementados no repositório

Estes cards têm evidência de implementação/código, mas não devem ser rotulados como produção até existir confirmação do deploy e aceite do ambiente:

| ID | Entrega | Evidência | Estado de publicação |
| --- | --- | --- | --- |
| BL-AUTH-001 | Cadastro, login, refresh, logout e papéis básicos | Endpoints em `AuthController`, serviço de autenticação, persistência de usuários/sessões e testes. | Deploy não confirmado |
| BL-AUTH-002 | Restringir e-mail ao domínio exato `telefonica.com` e aplicar política mínima de senha | `CorporateEmailPolicy`, validações no serviço e testes de domínio/senha. | Deploy não confirmado |
| BL-AUTH-005 | Rejeitar senhas acima de 72 bytes UTF-8 para evitar truncamento do BCrypt | Validação no cadastro/login e testes específicos. | Deploy não confirmado |
| Plataforma | Usar Java 25 LTS com Spring Boot 3.5.16 | `pom.xml`, workflow e documentação; commit `86acb42`. | Build/deploy pós-atualização não confirmado |
| DevOps | CI em push/PR e etapa condicionada de deploy DEV | `.github/workflows/ci-cd.yml`. | Workflow configurado; execução e deploy não confirmados |

## Cards ainda por implementar ou validar antes do piloto

O backlog registra estes itens como pendentes ou aguardando decisão. Não há evidência suficiente para chamá-los “em desenvolvimento” ou “prontos para envio”; são o caminho proposto para completar a Fase 1:

| Prioridade | Cards | Trabalho pendente / gate |
| --- | --- | --- |
| P0 - Identidade | BL-AUTH-003, BL-AUTH-004, BL-AUTH-006; NXT-033 a NXT-035, NXT-037, NXT-038 | REQ-AUTH-008: decisões e fluxo local implementados no repositório, mas testes automatizados, migração PostgreSQL e QA Postman/SQL seguem pendentes. Entra ID continua independente e aguardando DEC-017. |
| P0 - Acesso do piloto | BL-001, BL-021; NXT-002, NXT-010, NXT-011 | Escolher a equipe piloto e implementar/testar autorização de reuniões, transcrições e atas por tenant. BL-021 tambem depende da matriz aprovada de cargos/permissoes e do detalhamento do canal e destinatarios de distribuicao. |
| P0 - Reuniões e arquivos | BL-002, BL-003; NXT-003, NXT-013 a NXT-016 | Definir contratos e regras; criar reuniões/participantes e upload privado no Blob Storage, com metadados e validação. |
| P0 - Geração e revisão | BL-004 a BL-006; NXT-005, NXT-006, NXT-018, NXT-020, NXT-021, NXT-024 a NXT-027 | Integrar OpenAI no monólito da Fase 1; validar saída/evidências; criar rascunho revisável, versionamento, aprovação humana e exportação acordada. |
| P0 - QA e piloto | BL-QA-001 a BL-QA-005; BL-PILOT-001 a BL-PILOT-006 | Fechar decisões de segurança, validar REQ-AUTH-009 localmente pelo Product Owner, validar em PostgreSQL real, definir equipe/linha de base e executar/testar o fluxo principal do piloto até janeiro de 2027. REQ-MEETING-003 permanece fora do escopo mínimo deste marco. |
| P1 - Operação do MVP | BL-008; NXT-008, NXT-012, NXT-028 | Completar observabilidade mínima, correlação e suporte operacional sem antecipar auditoria completa ou arquitetura distribuída. |

## Demandas futuras por fase

| Fase | Cards/demandas | Condição |
| --- | --- | --- |
| Fase 2 - Escala interna | BL-015, BL-007, BL-010, BL-018, BL-019: mais equipes, auditoria completa, recuperação de processamento, Service Bus, múltiplos workers e notificações Teams. | Após piloto aprovado e gates de isolamento, qualidade, custo, suporte e capacidade. |
| Fase 3 - Produto SaaS | BL-012, BL-016 e quotas SaaS: `pgvector`, Redis, API Management, billing, planos e quotas. | Quando houver decisão de produto para oferta SaaS e requisitos de escala/comercialização. |
| Fase 4 - Enterprise | BL-013, BL-017: RLS obrigatório, banco dedicado por cliente, Azure OpenAI, compliance LGPD e retenção configurável. | Quando requisitos enterprise, regulatórios e de isolamento forem aprovados. |

## Critérios para mover um card para “produção”

Antes de marcar um card como produção, registrar pelo menos:

1. PR/commit integrado à branch de release;
2. CI e testes obrigatórios aprovados para esse commit;
3. deploy executado no ambiente identificado, com data/versão;
4. smoke test e critérios de aceite aprovados;
5. responsável pelo aceite e eventuais limitações/rollback.

## Referências oficiais

- [Arquitetura e próximos passos](./arquitetura-e-proximos-passos.md)
- [Backlog priorizado](./backlog.md)
- [Roadmap por fases](./roadmap.md)
- [Matriz de QA](./analise-qa.md)
- [Prompts de IA](./prompts-ia.md)
- [Workflow CI/CD](../.github/workflows/ci-cd.yml)
