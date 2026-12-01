# Especificação de implementação - REQ-AUTH-008

| Campo | Valor |
| --- | --- |
| Projeto | ATA AI |
| Revisado em | 01/12/2026 |
| Prioridade | P0 - bloqueador para afirmar que a verificação de e-mail está atendida |
| Fase | Fase 1 - MVP |
| Estado | Decisões DEC-AUTH-008-A/B/C aprovadas pelo solicitante; implementação no repositório, validação ainda pendente. |

## 1. Objetivo

Confirmar que a pessoa que cria uma conta controla o endereço corporativo informado. Até a confirmação, a conta deve permanecer pendente e não pode autenticar nem acessar recursos protegidos do ATA AI.

Este documento detalha o requisito existente **REQ-AUTH-008**. Não substitui os requisitos oficiais em [requisitos.md](./requisitos.md), as regras em [regras-de-negocio.md](./regras-de-negocio.md) nem as decisões pendentes sobre integração com Microsoft Entra ID.

## 2. Contexto antes desta implementacao

- Cadastro e login estão implementados com autenticação local.
- O cadastro aceita somente o domínio exato `telefonica.com`, sem diferenciar maiúsculas de minúsculas.
- A política de senha e o limite BCrypt de 72 bytes UTF-8 estão documentados como implementados.
- Antes desta implementacao, o cadastro criava contas habilitadas sem estado de verificacao, envio de codigo ou endpoint de confirmacao.
- O estado atual do codigo, as decisoes aprovadas e as evidencias de validacao estao registrados neste documento e em [req-auth-008-execution-evidence.md](./qa/req-auth-008-execution-evidence.md).
- A Fase 1 prevê Microsoft Entra ID, mas a decisão sobre substituir ou coexistir com a autenticação local continua aberta em DEC-017/NXT-038.
- Não presumir que implementar a confirmação por e-mail também conclui a integração com Entra ID.

## 3. Escopo

### Incluído

1. Criar contas elegíveis em estado pendente de verificação.
2. Gerar e enviar um código ao endereço corporativo cadastrado.
3. Confirmar o endereço com um código válido, não expirado e ainda utilizável.
4. Permitir reenvio respeitando intervalo mínimo de 30 segundos.
5. Impedir login, renovação de sessão e acesso protegido enquanto a conta não estiver verificada.
6. Tratar tentativas inválidas, expiração, reenvio, falha de entrega e contas preexistentes.
7. Testar os fluxos automatizados e fornecer cenários de validação via Postman e consultas SQL seguras.

### Fora do escopo

- Integrar ou provisionar identidades no Microsoft Entra ID.
- Recuperação de senha, MFA, SSO ou ciclo de vida administrativo de contas.
- Alterar a política corporativa de domínio ou senha já definida.
- Service Bus, workers, microserviços ou infraestrutura de fases futuras.
- Criar painel administrativo de verificação.

## 4. Atores

| Ator | Necessidade |
| --- | --- |
| Pessoa usuária corporativa | Criar a conta, receber o código, confirmar o endereço e então entrar no ATA AI. |
| Serviço de autenticação | Manter o estado pendente/confirmado e permitir acesso somente após confirmação válida. |
| Serviço de entrega de e-mail | Enviar o código sem expô-lo a logs, respostas de API ou consultas de validação. |
| QA/Desenvolvimento | Validar caminhos positivos, negativos, limites de tempo e proteção contra abuso. |

## 5. Fluxo principal

1. A pessoa envia o cadastro com e-mail corporativo e senha válida.
2. O sistema aplica as regras existentes de domínio, normalização, duplicidade e senha.
3. A conta é criada em estado **pendente de verificação** e não recebe tokens de acesso ou refresh.
4. O sistema cria um desafio de verificação e solicita o envio do código ao e-mail cadastrado.
5. A pessoa informa o código recebido.
6. O sistema confirma a conta somente se o código corresponder, não tiver expirado e não tiver sido consumido ou invalidado.
7. Depois da confirmação, login passa a poder emitir tokens conforme o fluxo existente.
8. Se o código não chegar, a pessoa pode solicitar reenvio respeitando a janela de 30 segundos e os limites adicionais que forem aprovados.

## 6. Regras funcionais e critérios de aceite

### REQ-AUTH-008 - Confirmação obrigatória antes do acesso

| ID | Regra verificável |
| --- | --- |
| CA-01 | Dado um cadastro válido para endereço `telefonica.com`, quando a conta for criada, então ela fica pendente de verificação e não recebe access token nem refresh token. |
| CA-02 | Dada uma conta pendente, quando tentar login com senha correta, então o sistema não emite tokens e não concede acesso protegido. A resposta não deve revelar detalhes que permitam enumerar contas. |
| CA-03 | Dada uma conta pendente com refresh token preexistente, quando tentar renovar a sessão, então a renovação é negada. |
| CA-04 | Dado um código vigente e correto, quando for confirmado para a conta correspondente, então a conta passa para verificada e o código não pode ser usado novamente. |
| CA-05 | Dado um código incorreto, expirado, consumido, invalidado ou associado a outra conta, quando submetido, então a conta permanece pendente e nenhum token é emitido. |
| CA-06 | Dado que o código expira 5 minutos após a emissão, quando enviado no instante de expiração ou depois dele, então é rejeitado. O limite temporal deve usar relógio controlável em testes. |
| CA-07 | Dado o último envio, quando solicitarem outro código antes de completar 30 segundos, então o reenvio é recusado; ao completar 30 segundos, pode prosseguir se os demais limites permitirem. |
| CA-08 | Dado endereço fora do domínio exato `telefonica.com`, quando houver tentativa de cadastro, então nenhuma conta ou desafio elegível é criado e nenhuma mensagem de verificação é enviada. |
| CA-09 | Dado que o serviço de e-mail falhe ou expire, então a conta não é marcada como verificada e não recebe acesso. A falha fica observável para operação, sem código ou conteúdo sensível em logs. |
| CA-10 | Dado um endereço já cadastrado, quando houver novo pedido de cadastro ou reenvio, então as respostas não devem permitir descobrir a existência da conta; a pessoa legítima deve ter um caminho seguro para solicitar novo envio. |
| CA-11 | Dada uma conta já verificada, quando um código antigo for submetido ou um reenvio for solicitado, então não ocorre regressão para estado pendente nem envio desnecessário de novo código. |
| CA-12 | Em qualquer fluxo, senha, código bruto, token e segredo de provedor não aparecem em respostas, logs de aplicação nem exemplos/consultas SQL de QA. |
| CA-13 | O mecanismo de verificação não altera os papéis: cadastro público continua atribuindo somente `USER`. |

## 7. Contrato de API esperado

Os caminhos e formatos abaixo foram implementados como contrato da Fase 1; os exemplos e status HTTP observados no codigo estao resumidos na [especificacao de validacao REQ-AUTH-009](./especificacao-req-auth-009.md).

### 7.1 Cadastro

- **Operação atual:** `POST /api/v1/auth/register`
- **Entrada:** e-mail e senha, conforme DTO de cadastro existente.
- **Resultado esperado:** cadastro aceito e verificação pendente; não retornar tokens.
- **Resposta:** `202 Accepted` com estado `PENDING_VERIFICATION` e mensagem segura indicando que, se a conta puder ser criada, instruções serão enviadas ao endereço informado.
- Não incluir código de confirmação, hash, segredo de entrega ou dado sensível na resposta.

### 7.2 Confirmar código

- **Operação:** `POST /api/v1/auth/verification/confirm`
- **Entrada mínima:** endereço/identificador da conta e código informado.
- **Sucesso:** confirmar a conta e retornar confirmação sem tokens; o login normal ocorre em seguida.
- **Falha:** resposta segura para código inválido/expirado/consumido, sem alterar a conta.
- Nunca aceitar confirmação para uma conta diferente daquela associada ao desafio.

### 7.3 Reenviar código

- **Operação:** `POST /api/v1/auth/verification/resend`
- **Entrada mínima:** endereço/identificador informado no cadastro.
- **Resultado:** resposta uniforme que não confirme se a conta existe. Reenvio real somente para conta pendente, depois de 30 segundos e dentro dos limites aprovados.
- A API não deve retornar o código, prazo interno detalhado ou resultado que permita enumeração.

### 7.4 Login, refresh e rotas protegidas

- `POST /api/v1/auth/login` não emite tokens para conta pendente.
- `POST /api/v1/auth/refresh` não renova sessão para conta pendente.
- Rotas protegidas não podem aceitar identidade cuja verificação deixou de ser válida.
- A politica aprovada revoga refresh sessions existentes e rejeita JWTs legados sem `email_verified=true`; bloquear somente novos logins nao e suficiente.

## 8. Estado e dados de domínio

O agente deve definir o modelo final e a migração respeitando os comportamentos abaixo:

### Conta

- Identificador e e-mail canônico já usados pelo contexto de identidade.
- Estado de verificação explícito, no mínimo pendente/verificado.
- Data/hora de confirmação, preenchida somente após confirmação válida.
- O estado de verificacao e separado de `enabled`; conta habilitada nao implica e-mail verificado.

### Desafio de verificação

- Referência à conta, sem confiar apenas em valores enviados pelo cliente.
- Material de verificação armazenado de forma segura; não persistir código em texto claro.
- Data/hora de emissão, expiração, consumo/invalidação e metadados mínimos para intervalo de reenvio e limites.
- Deve ser possível invalidar o desafio anterior quando a regra aprovada exigir.
- Consultas de QA devem conseguir verificar estado e tempos sem selecionar código, senha, tokens ou segredos.

### Integridade e concorrência

- Duas confirmações concorrentes do mesmo código não podem gerar duas operações de confirmação inconsistentes.
- Reenvios concorrentes sao serializados pela conta e nao podem violar o intervalo minimo nem deixar multiplos desafios ativos.
- A criação/atualização da conta e do desafio precisa evitar estado confirmado sem código validado ou conta pendente sem caminho recuperável de envio.
- A migração precisa funcionar sobre banco vazio e banco já migrado; não alterar dados silenciosamente.

## 9. Segurança, privacidade e abuso

1. Gerar códigos com fonte aleatória criptograficamente segura.
2. Não persistir código em texto claro. O material persistido usa HMAC-SHA256 com pepper de pelo menos 32 bytes obtido da configuração, protegendo a baixa entropia contra tentativa offline após vazamento do banco.
3. Limitar tentativas de confirmação e frequência de reenvio por conta, com resposta uniforme, usando os limites aprovados em DEC-AUTH-008-A.
4. Nunca enviar código por canal diferente do e-mail cadastrado.
5. Não incluir código em logs, traces, métricas, mensagens de erro, artefatos CI, Postman compartilhado ou consultas de QA.
6. Aplicar expiração em UTC e comparar com relógio do servidor, não com horário informado pelo cliente.
7. Não permitir que alteração de e-mail reutilize automaticamente um desafio emitido para endereço anterior.
8. Proteger endpoints contra enumeração de usuários; cadastros duplicados, contas verificadas e pedidos de reenvio devem ter comportamento externo cuidadosamente uniforme.
9. Auditar os eventos essenciais (solicitação, envio/falha, confirmação, expiração/bloqueio) com identificador, horário e resultado, sem armazenar o código ou o corpo do e-mail.
10. Manter a solução como parte do monólito da Fase 1; não introduzir Service Bus, workers ou microserviços para esta funcionalidade.

## 10. Tratamento de falhas

| Falha | Comportamento exigido |
| --- | --- |
| Provedor de e-mail indisponível | Conta continua pendente; nenhum token é emitido; falha é registrada sem dados sensíveis; permitir recuperação/reenvio conforme limites. |
| Timeout após submissão do cadastro | Não criar contas duplicadas em retry; retornar estado seguro e permitir que a pessoa peça reenvio. |
| Código inválido/expirado | Negar confirmação; preservar estado pendente; contar tentativa de acordo com limites aprovados. |
| Banco indisponível | Não confirmar conta nem afirmar sucesso; propagar falha de forma observável e segura. |
| Reenvio precoce | Negar envio antes de 30 segundos; não gerar nem enviar outro código. |
| Falha após envio mas antes de registrar estado | O desafio `PENDING_DELIVERY` continua elegível para confirmação, evitando que um código entregue se torne impossível de validar; testes automatizados/operacionais dessa falha ainda precisam ser executados. |

## 11. Contas e sessões preexistentes

Esta transicao exige cuidado porque existem contas criadas antes da verificacao.

**Decisão aprovada:** no rollout, tratar contas antigas como pendentes até confirmarem o endereço; revogar refresh sessions existentes; rejeitar access tokens emitidos anteriormente. A migração aplica a transição; o validador JWT exige `email_verified=true`, claim ausente em tokens legados.

O mecanismo aplicado nao faz grandfathering: contas antigas ficam pendentes, refresh sessions sao revogadas e JWTs legados sem o claim de verificacao sao rejeitados.

## 12. Decisões aprovadas

O solicitante aprovou as decisões abaixo antes da fixação dos parâmetros de segurança. Elas também estão registradas em [decisoes.md](./decisoes.md). A decisão de Microsoft Entra ID permanece separada em DEC-017 e não integra esta tarefa.

Os identificadores DEC-AUTH-008-A/B/C representam decisões aprovadas e registradas em `docs/decisoes.md`.

| ID | Decisão aprovada | Parâmetros |
| --- | --- | --- |
| DEC-AUTH-008-A | Formato e limites do código | Código numérico de 6 dígitos; até 5 tentativas por desafio; até 5 envios por conta em 60 minutos, além do cooldown de 30 segundos; respostas de reenvio uniformes. |
| DEC-AUTH-008-B | Desafio anterior e falha de entrega | Um único desafio ativo; novo desafio invalida o anterior; falha do provedor mantém a conta pendente e permite recuperação após cooldown. |
| DEC-AUTH-008-C | Contas preexistentes e tokens | Contas existentes ficam não verificadas; refresh sessions são revogadas; JWTs antigos são rejeitados pela ausência do claim obrigatório. Entra ID segue fora do escopo e continua pendente em DEC-017. |

Os parâmetros aprovados preservam os requisitos fixos: domínio exato `telefonica.com`, confirmação antes do acesso, expiração de 5 minutos e intervalo de reenvio de 30 segundos.

## 13. Matriz de testes

### Unitários

- Conta inicia pendente e só muda após confirmação válida.
- Código correto, incorreto, expirado no limite, expirado após o limite, consumido e invalidado.
- Intervalo de reenvio em 29.999 ms e 30.000 ms.
- Contadores de tentativa/envio nos limites aprovados e uma unidade acima.
- Relógio controlado; sem dependência de `sleep`.
- Verificação concorrente e reenvio concorrente não violam invariantes.
- Falha do provedor mantém estado não verificado.

### Integração HTTP e autenticação

- Cadastro elegível retorna estado pendente e não retorna access/refresh tokens.
- Login pendente é negado mesmo com senha correta.
- Refresh de conta pendente é negado.
- Acesso protegido com sessão/token legado segue a decisão de migração aprovada.
- Confirmação válida permite login subsequente.
- Reenvio antes/depois de 30 segundos responde corretamente.
- Respostas para cadastro duplicado/reenvio não enumeram contas.
- Domínio fora de `telefonica.com` e regras de senha continuam cobertos sem regressão.

### Banco e migrações

- Executar migração em banco vazio e em banco com contas/sessões atuais.
- Conferir estado pendente/verificado, expiração e timestamps com dados sintéticos.
- Confirmar que código bruto, senha e tokens não são persistidos/selecionados em consultas de QA.
- Testar consistência em falha parcial e corrida de reenvio/confirmação no mecanismo de banco suportado pelo projeto.
- Preferir PostgreSQL real no gate de integração; H2 pode complementar, mas não substituir evidência para migração, locking ou concorrência.

### Postman / SQL - REQ-AUTH-009

Entregar exemplos seguros para:

1. cadastro válido;
2. tentativa de login antes da confirmação;
3. confirmação inválida e expirada;
4. confirmação válida seguida de login;
5. reenvio antes e depois do cooldown;
6. falha/duplicidade sem enumeração;
7. comportamento de contas e sessões existentes conforme decisão.

As consultas SQL devem usar contas de teste e selecionar apenas identificador, estado de verificação, datas e contadores permitidos. Não consultar senha, código bruto, token ou segredo. Não executar verificações mutáveis em produção.

## 14. Critérios de conclusão para o card

REQ-AUTH-008 permanece sem aceite final até que todos os critérios de aceite sejam verificados; a migração e os testes unitários/de integração passem; as evidências de PostgreSQL suportado sejam registradas; os exemplos Postman/SQL de REQ-AUTH-009 sejam revisados; e os contratos/API e documentos relacionados estejam atualizados. A evidência deve confirmar que não há emissão prematura de tokens, acesso por contas pendentes, sucesso falso em falhas ou exposição de códigos, senhas, tokens e segredos.

## 15. Tarefa pronta para encaminhar ao agente de desenvolvimento

> Implemente o requisito existente **REQ-AUTH-008** no fluxo de identidade do ATA AI usando as decisões aprovadas DEC-AUTH-008-A/B/C e mantendo o escopo da Fase 1. Preserve as regras existentes de domínio `telefonica.com`, senha, papéis, JWT e refresh token. A conta deve ficar pendente até confirmar o código, com validade de 5 minutos e reenvio somente após 30 segundos. Bloqueie login, refresh e acesso protegido para conta não verificada, incluindo o tratamento aprovado para sessões/tokens preexistentes. Não exponha código em resposta, banco de QA ou logs. Inclua migração compatível com contas existentes, testes unitários e de integração, cenários Postman/SQL seguros, atualização da documentação e evidências dos comandos executados. Não implemente Microsoft Entra ID nesta tarefa nem introduza componentes de fases posteriores. Se a decisão de identidade ou de migração impedir implementação segura, pare nesse ponto e reporte a decisão necessária, sem entregar comportamento parcial como concluído.

## 16. Referências

- [Requisitos oficiais](./requisitos.md) - REQ-AUTH-008 e REQ-AUTH-009.
- [Regras de negócio](./regras-de-negocio.md) - cadastro e verificação de e-mail.
- [Histórias de usuário](./historias.md) - HIS-AUTH-001, HIS-AUTH-002, HIS-AUTH-005 e HIS-AUTH-006.
- [Arquitetura das novas funcionalidades de acesso](./arquitetura-novas-features-acesso.md).
- [Decisões do projeto](./decisoes.md) - DEC-009 e DEC-017.
- [Backlog priorizado](./backlog.md) - BL-AUTH-003, BL-AUTH-004, BL-AUTH-006 e NXT-033 a NXT-038.
- [Análise de QA](./analise-qa.md).
