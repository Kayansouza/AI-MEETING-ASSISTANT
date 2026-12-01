# Arquitetura das Novas Funcionalidades de Acesso

**Projeto:** ATA AI  
**Revisão:** 26/11/2026  
**Status:** proposta para análise  
**Escopo:** somente as novas regras de cadastro corporativo, senha, verificação por e-mail e validação via Postman/SQL. Esta proposta não redescreve login, JWT ou arquitetura geral já existentes.

## Objetivo

Adicionar uma etapa de elegibilidade e verificação ao fluxo atual de autenticação, liberando o acesso à automação somente depois que a conta corporativa confirmar o código enviado por e-mail.

## Novas funcionalidades

| ID | Funcionalidade | Regra definida | Estado |
| --- | --- | --- | --- |
| REQ-AUTH-006 | Exigir e-mail corporativo | Aceitar somente endereços cujo domínio seja exatamente `telefonica.com`, como `YamiSukehiro@telefonica.com`; rejeitar outros domínios | Implementado no cadastro e login |
| REQ-AUTH-007 | Validar complexidade da senha | Mínimo de 8 caracteres, com maiúscula, minúscula, número e caractere especial; rejeitar acima de 72 bytes UTF-8 sem truncar | Implementado |
| REQ-AUTH-008 | Confirmar e-mail | Código de 6 dígitos, válido por 5 minutos; cooldown de 30 segundos; confirmação obrigatória antes do acesso | Implementado no repositório; validação pendente |
| REQ-AUTH-009 | Validar o fluxo | Usar Postman para chamadas à API e SQL para conferir estado persistido, sem consultar segredos | Planejado |

Os requisitos REQ-AUTH-006 e REQ-AUTH-007 foram implementados. O fluxo local de confirmação por e-mail está no repositório; o aceite operacional continua pendente. Microsoft Entra ID permanece fora do escopo desta entrega.

## Visão de fluxo da nova funcionalidade

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
```mermaid
flowchart TD
    subgraph NewUser["Usuario corporativo"]
        NewPerson["Pessoa usuaria"]
    end
    subgraph NewApi["Extensoes de identidade"]
        NewRegistration["Cadastro e validacao"]
        NewCodeSend["Solicitacao de codigo"]
        NewCodeCheck["Confirmacao do codigo"]
        NewResend["Reenvio controlado"]
        NewAccessGate["Regra de acesso verificado"]
    end
    subgraph NewStorage["Estado da nova funcionalidade"]
        NewAccountState[("Conta e status de verificacao")]
        NewChallengeState[("Desafio e prazo do codigo")]
    end
    subgraph NewEmail["Entrega de email a definir"]
        NewDelivery["Servico de email"]
    end
    subgraph NewValidation["Validacao da entrega"]
        NewPostman["Testes de API no Postman"]
        NewSql["Consultas SQL de verificacao"]
    end

    NewPerson -->|"dados de cadastro"| NewRegistration
    NewRegistration -->|"valida dominio e senha"| NewAccountState
    NewRegistration -->|"cria verificacao pendente"| NewCodeSend
    NewCodeSend -->|"registra desafio e expiracao"| NewChallengeState
    NewCodeSend -->|"solicita envio"| NewDelivery
    NewDelivery -->|"envia codigo"| NewPerson
    NewPerson -->|"informa codigo recebido"| NewCodeCheck
    NewCodeCheck -->|"confere codigo e validade"| NewChallengeState
    NewCodeCheck -->|"confirma conta"| NewAccountState
    NewPerson -->|"solicita novo codigo"| NewResend
    NewResend -->|"confere intervalo de 30 segundos"| NewChallengeState
    NewResend -->|"solicita novo envio"| NewDelivery
    NewAccountState -->|"somente conta confirmada"| NewAccessGate
    NewPostman -->|"exercita os fluxos"| NewRegistration
    NewPostman -->|"exercita confirmacao e reenvio"| NewCodeCheck
    NewSql -->|"confere estado e prazos sem segredos"| NewAccountState
    NewSql -->|"confere metadados sem codigo bruto"| NewChallengeState
```

## Integração proposta com autenticação existente

1. **Cadastro:** validar o domínio e a senha antes de criar a conta. Se válida, deixar a conta como pendente e iniciar o envio do código.
2. **Confirmação:** validar o código e seu prazo; somente uma confirmação válida altera a conta para verificada.
3. **Reenvio:** recusar solicitação antes de 30 segundos desde o envio anterior. Limites adicionais e o efeito sobre códigos anteriores aguardam decisão.
4. **Acesso:** impedir emissão de nova sessão para conta não verificada. A política para refresh tokens e sessões que existam antes da mudança depende da decisão de transição.
5. **Entrega de e-mail:** manter o mecanismo de envio substituível; provedor, falhas e configuração ainda serão escolhidos.
6. **Persistência:** guardar o estado de verificação e dados mínimos para controlar validade e reenvio. O armazenamento seguro do código ainda requer decisão técnica; código bruto não deve ser exposto em consultas SQL de teste.

## Tarefas de implementação e validação

As tarefas abaixo são somente as relacionadas a estas novas funcionalidades. Dependências e critérios detalhados permanecem no [documento geral de arquitetura e próximos passos](./arquitetura-e-proximos-passos.md).

| Ordem | ID | Tarefa | Critério de conclusão |
| --- | --- | --- | --- |
| 1 | NXT-033 | Fechar regras de código e entrega de e-mail | Formato, tentativas, reenvios, códigos anteriores, falha de envio e provedor definidos |
| 2 | NXT-036 | Resolver o limite máximo da senha | Concluido: rejeitar acima de 72 bytes UTF-8 sem truncar |
| 3 | NXT-037 | Definir transição de contas existentes | Decidido se contas e sessões atuais precisam de confirmação, revogação ou outra transição |
| 4 | NXT-034 | Implementar verificação de e-mail | Conta elegível fica pendente até confirmação; código expira em 5 min; reenvio só após 30 s |
| 5 | NXT-035 | Validar API com Postman e persistência com SQL | Cenários positivos e negativos passam; SQL confirma estado e prazos sem expor senha, código ou segredos |

## Cenários mínimos de validação

### Postman

- Cadastro com domínio permitido e senha válida inicia a verificação.
- Cadastro com domínio não permitido é rejeitado.
- Senha sem requisito de complexidade é rejeitada.
- Código válido confirma a conta.
- Código inválido ou expirado não libera acesso.
- Solicitação de reenvio antes de 30 segundos é rejeitada; após o intervalo, é permitida.
- Conta não confirmada não recebe acesso à automação.
- A transição de contas e sessões anteriores segue a política aprovada.

### SQL

- Conferir estado pendente e confirmado da conta.
- Conferir timestamps e metadados usados para expiração e intervalo de reenvio.
- Não selecionar, exibir ou copiar senha, código bruto ou segredo para validar o fluxo.
- Executar consultas em ambiente de teste autorizado e sem alterar estado de produção.

## Decisões ainda pendentes

- Aceitar somente o domínio exato `telefonica.com`, sem aliases nem subdomínios; comparar o domínio sem diferenciar maiúsculas de minúsculas.
- Definir caracteres especiais aceitos e comportamento para senhas acima de 72 bytes.
- Definir tamanho/formato do código, número máximo de tentativas e reenvios e invalidação após novo envio.
- Definir armazenamento seguro do código e tratamento de falha/indisponibilidade de e-mail.
- Definir tratamento de contas cadastradas e sessões ativas antes da ativação da verificação.

## Referências

- [Requisitos de autenticação](./requisitos.md)
- [Histórias de usuário](./historias.md)
- [Regras de negócio](./regras-de-negocio.md)
- [Backlog priorizado](./backlog.md)
- [Decisões do projeto](./decisoes.md)
