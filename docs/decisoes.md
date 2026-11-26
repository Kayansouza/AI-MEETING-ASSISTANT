# Decisoes do Projeto

## DEC-001 - Arquitetura modular

Status: Aceita.

O produto sera iniciado como monolito modular por contexto de negocio. O deploy podera separar API e worker usando a mesma base de codigo.

Consequencia:

- Limites atuais devem ser respeitados mesmo dentro de um unico processo.
- Extracao de contexto dependera de escala, propriedade ou necessidade operacional.

## DEC-002 - Java e Spring como plataforma

Status: Aceita.

Baseline atual:

- Java 21 LTS.
- Spring Boot 3.4.4.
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

Container Apps, PostgreSQL Flexible Server, Blob Storage, Service Bus, Key Vault e Application Insights compoem o desenho operacional previsto.

Os itens externos nao devem ser considerados implementados apenas por aparecerem nesta decisao.

## DEC-006 - Refresh token rotativo

Status: Implementada.

Sessoes usam refresh token opaco com hash persistido. A reutilizacao revoga a familia.

## DEC-007 - IA como port nao confiavel

Status: Aceita.

A integracao com modelo sera abstraida por uma porta da aplicacao. Respostas serao validadas antes da persistencia e nao serao aprovadas automaticamente.

## DEC-008 - Elegibilidade de cadastro

Status: Implementado para cadastro, login, renovacao e validacao de JWT; a confirmacao de e-mail continua pendente conforme DEC-009.

O acesso a automacao deve ser exclusivo para usuarios com e-mail do dominio corporativo exato `telefonica.com`, como `YamiSukehiro@telefonica.com`. E-mails de outros dominios, aliases e subdominios nao sao aceitos. A comparacao do dominio nao diferencia maiusculas de minusculas. A senha deve conter pelo menos 8 caracteres, incluindo maiuscula, minuscula, numero e caractere especial.

## DEC-009 - Verificacao de e-mail

Status: Requisito informado; implementacao pendente.

O usuario deve confirmar um codigo recebido por e-mail antes de acessar a automacao. O codigo expira em 5 minutos e novo envio pode ser solicitado depois de 30 segundos.

Pendente de decisao: formato/tamanho do codigo, limites de tentativas e reenvios, comportamento de codigos anteriores, mecanismo seguro de armazenamento e tratamento de contas/sessoes existentes.

## DEC-010 - Validacao da API de autenticacao

Status: Abordagem de validacao informada.

Os fluxos devem ser exercitados pelo Postman e o estado persistido deve ser conferido com SQL, sem expor senhas ou codigos de verificacao.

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
