# Decisoes do Projeto

## DEC-001 - Arquitetura modular

Status: Aceita.

Na Fase 1, manter a aplicacao como um unico monolito modular por contexto de negocio, sem microservicos. A separacao de API e workers e avaliada a partir da Fase 2, conforme a necessidade de escala.

Consequencia:

- Limites atuais devem ser respeitados mesmo dentro de um unico processo.
- Extracao de contexto dependera de escala, propriedade ou necessidade operacional.

## DEC-002 - Java e Spring como plataforma

Status: Aceita.

Baseline atual:

- Java 25 LTS.
- Spring Boot 3.5.16.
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

O desenho operacional historico cita Container Apps, PostgreSQL Flexible Server, Blob Storage, Service Bus, Key Vault e Application Insights. A separacao por fase esta em [roadmap.md](./roadmap.md): Service Bus fica na Fase 2; Container Apps, Key Vault e Application Insights ainda requerem decisao especifica.

Os itens externos nao devem ser considerados implementados apenas por aparecerem nesta decisao.

## DEC-006 - Refresh token rotativo

Status: Implementada.

Sessoes usam refresh token opaco com hash persistido. A reutilizacao revoga a familia.

## DEC-007 - IA como port nao confiavel

Status: Aceita.

A integracao com modelo sera abstraida por uma porta da aplicacao. Respostas serao validadas antes da persistencia e nao serao aprovadas automaticamente.

## DEC-008 - Elegibilidade de cadastro

Status: Implementado para cadastro, login, renovacao e validacao de JWT; ver DEC-009 e DEC-AUTH-008-A/B/C para verificacao de e-mail.

O acesso a automacao deve ser exclusivo para usuarios com e-mail do dominio corporativo exato `telefonica.com`, como `YamiSukehiro@telefonica.com`. E-mails de outros dominios, aliases e subdominios nao sao aceitos. A comparacao do dominio nao diferencia maiusculas de minusculas. A senha deve conter pelo menos 8 caracteres, incluindo maiuscula, minuscula, numero e caractere especial.

## DEC-009 - Verificacao de e-mail

Status: Aprovada; implementacao local presente, aceite final condicionado a testes e validacao de QA.

O usuario deve confirmar um codigo recebido por e-mail antes de acessar a automacao. O codigo expira 5 minutos apos o envio e novo envio pode ser solicitado depois de 30 segundos. Os parametros complementares aprovados estao registrados em DEC-AUTH-008-A/B/C.

## DEC-010 - Validacao da API de autenticacao

Status: Abordagem de validacao informada.

Os fluxos devem ser exercitados pelo Postman e o estado persistido deve ser conferido com SQL, sem expor senhas ou codigos de verificacao.

## DEC-AUTH-008-A - Formato e limites do codigo

Status: Aprovada pelo solicitante.

- Codigo numerico de 6 digitos.
- Ate 5 tentativas por desafio.
- Ate 5 envios por conta em uma janela de 60 minutos, alem do cooldown obrigatorio de 30 segundos.
- Reenvios e respostas permanecem uniformes para nao confirmar a existencia/estado da conta.

## DEC-AUTH-008-B - Desafio anterior e falha de entrega

Status: Aprovada pelo solicitante.

- Um unico desafio ativo por conta.
- A criacao de um novo desafio invalida o anterior.
- A falha do provedor nao verifica a conta; a conta permanece pendente e pode recuperar o fluxo com novo pedido apos o cooldown.
- O codigo e armazenado como HMAC-SHA256 usando pepper de configuracao; o valor bruto so e entregue ao adaptador de e-mail.

## DEC-AUTH-008-C - Contas preexistentes e identidade

Status: Aprovada pelo solicitante para a transicao de contas existentes.

- Todas as contas existentes sao tratadas como nao verificadas na migracao.
- Refresh sessions existentes sao revogadas.
- JWTs antigos sao rejeitados pelo validador, que exige `email_verified=true`.
- Microsoft Entra ID nao foi decidido por esta aprovacao e permanece fora do escopo desta entrega; DEC-017 continua pendente.

## DEC-011 - Limite maximo de senha

Status: Decidido e implementado.

Manter BCrypt e rejeitar explicitamente senhas cuja representacao UTF-8 exceda 72 bytes, com erro de validacao no cadastro. Nunca truncar a senha. No login, rejeitar a tentativa com erro generico de credenciais invalidas antes de chamar BCrypt, evitando que um sufixo seja ignorado.

## DEC-012 - Piloto antes da expansao

Status: Direcao informada pelo Product Owner.

O sistema sera utilizado inicialmente por uma unica equipe em formato de piloto. A expansao para outras equipes ocorrera somente depois da avaliacao dos resultados e dos criterios de saida do piloto.

## DEC-013 - Metas do piloto

Status: Proposta pendente de aprovacao.

Metas numericas para tempo, adocao, qualidade, satisfacao, confiabilidade e custo devem ser aprovadas pelo sponsor e pela equipe piloto apos registrar uma linha de base. Valores candidatos estao em [business-case-piloto.md](./business-case-piloto.md).

## DEC-014 - Roadmap de seis meses

Status: Proposta, nao compromisso de entrega.

O roadmap em meses relativos depende de capacidade de equipe, decisoes de produto, provedor de e-mail/IA, seguranca e resultados dos gates do piloto.

## DEC-015 - Validacao do fluxo AS-IS

Status: Pendente de validacao com a equipe piloto.

O fluxo operacional atual descrito em [business-case-piloto.md](./business-case-piloto.md) e somente uma hipotese de descoberta; entrevistas e observacao do trabalho real devem confirma-lo ou substitui-lo antes de usar os dados como linha de base.

## DEC-016 - Roadmap do produto em quatro fases

Status: Direcao informada pelo Product Owner.

1. **Fase 1 - MVP (em andamento):** Spring Boot, PostgreSQL, Blob Storage, OpenAI e Entra ID; sem busca vetorial, dashboards complexos, microservicos, Service Bus ou multiplos workers.
2. **Fase 2 - Escala interna:** Service Bus, multiplos workers, auditoria completa e notificacoes Teams.
3. **Fase 3 - Produto SaaS:** pgvector, Redis, API Management, billing, planos e quotas.
4. **Fase 4 - Enterprise:** RLS obrigatorio, banco dedicado por cliente, Azure OpenAI, compliance LGPD e retencao configuravel.

A Fase 1 comeca com uma unica equipe piloto. A expansao depende dos gates registrados no [roadmap](./roadmap.md).

## DEC-017 - Microsoft Entra ID na Fase 1

Status: Tecnologia indicada; desenho de identidade pendente.

Microsoft Entra ID integra o escopo da Fase 1, mas ainda e necessario decidir como ele substitui ou coexiste com login local, senha e verificacao por codigo de e-mail. A integracao nao esta confirmada como implementada no repositorio.

## DEC-018 - Acesso gerencial e distribuicao de atas no tenant

Status: Direcao de produto informada; modelo de papeis e detalhes de distribuicao pendentes.

- Gerente, Gestor, especialista e diretor devem ter acesso total aos recursos de negocio da propria equipe/tenant, sem acesso global a outros tenants ou a administracao global do sistema.
- Esses usuarios podem escolher destinatarios e distribuir atas/minutas quantas vezes forem necessarias, sem limite funcional de reenvios.
- Cada envio deve ser registrado, sem substituir o historico anterior.
- Ainda precisam ser definidos o mapeamento dos cargos para os papeis/permissoes atuais, o escopo dos destinatarios, o canal de distribuicao e se rascunhos podem ser enviados.

Esta decisao nao confirma implementacao. O desenvolvimento depende da aprovacao dos detalhes pendentes e deve respeitar o escopo da Fase 1.

## DEC-019 - Marco do piloto testado ate janeiro de 2027

Status: Prazo e escopo minimo informados pelo Product Owner; dia exato e amostra pendentes.

- O piloto da Fase 1 deve ser executado e testado ate janeiro de 2027 com uma equipe.
- O escopo minimo confirmado e o fluxo principal: envio de transcricao, geracao da ata, revisao humana e aprovacao.
- A reuniao individual com automacao ativa durante a sessao (REQ-MEETING-003) nao e requisito para este marco e permanece como demanda separada.
- A entrega so pode ser declarada concluida com cenarios executados, resultados/evidencias registrados e decisao do gate documentada. Teste realizado nao significa automaticamente aprovacao para expandir.
- O prazo nao dispensa o gate de QA nem autoriza ignorar bloqueios de seguranca, privacidade ou isolamento.
- O dia exato, a amostra minima e o ambiente de teste ainda precisam ser definidos.

Este marco tem prioridade sobre o cronograma indicativo de seis meses registrado em DEC-014 e no [roadmap](./roadmap.md). Ele nao declara que desenvolvimento, deploy ou testes ja ocorreram.
