# Especificação de validação - REQ-AUTH-009

| Campo | Valor |
| --- | --- |
| Projeto | ATA AI |
| Revisado em | 01/12/2026 |
| Prioridade | P0 - gate de validação da verificação de e-mail |
| Fase | Fase 1 - MVP |
| Estado | Plano para execução local; cenários ainda não executados nesta máquina |

## 1. Objetivo

Definir como validar o cadastro e a confirmação de e-mail da conta usando chamadas HTTP pelo Postman e consultas SQL somente de leitura. Os testes devem comprovar que as regras funcionam de ponta a ponta e que senhas, códigos, tokens e segredos não são expostos.

Esta especificação cobre **REQ-AUTH-009** e depende da implementação de **REQ-AUTH-008**. Todos os cenários manuais descritos aqui devem ser executados na máquina local do usuário contra a API e o PostgreSQL locais, com e-mail capturado por SMTP sink local. A coleção não deve ser apontada para DEV, HML, produção ou serviços externos. Esta validação não substitui os testes unitários/de integração.

## 2. Escopo

### Incluído

- Cadastro corporativo válido e rejeições de domínio/senha.
- Estado pendente após cadastro e bloqueio de login/refresh antes da confirmação.
- Entrega, confirmação, expiração e reenvio do código.
- Rejeição de códigos inválidos, expirados, consumidos ou invalidados.
- Consistência entre respostas da API e estado persistido.
- Verificação segura do tratamento de erros de e-mail e contas/sessões preexistentes, conforme decisões aprovadas para REQ-AUTH-008.
- Evidências reproduzíveis em Postman e consultas SQL não mutáveis.

### Fora do escopo

- Carga ou teste de stress; os SLOs e limites de volume ainda precisam de definição.
- Testes em ambientes remotos, incluindo DEV, HML e produção, ou com usuários/dados reais.
- Entrega de e-mail para servidor SMTP real ou caixa corporativa externa.
- Testes de Microsoft Entra ID; a integração segue como decisão separada.
- Inspecionar ou exportar valores de senha, hash, código bruto, token ou segredo.
- Usar SQL para criar, confirmar ou alterar contas; as mudanças funcionais devem passar pela API.

## 3. Dependências e pré-condições

O REQ-AUTH-009 só pode ser executado como aceite final quando:

1. REQ-AUTH-008 estiver implementado localmente, incluindo a migração V2.
2. As decisões DEC-AUTH-008-A/B/C estiverem aprovadas e registradas. Microsoft Entra ID continua fora do escopo deste teste, conforme DEC-017.
3. Contratos dos endpoints e respostas estiverem revisados contra o commit sob teste.
4. A API usar `http://localhost:8080` e o PostgreSQL local. A coleção Postman contém `baseUrl` local por padrão; não substituir por hostname/IP remoto.
5. O SMTP estiver configurado para um sink local (por exemplo, Mailpit em `localhost:1025`), sem relay para a Internet. Usar destinatário sintético em `telefonica.com`; o sink deve capturar a mensagem localmente.
6. O usuário SQL conectado ao banco local for read-only; a aplicação pode precisar de credenciais próprias para executar migrations e gravar os fluxos de teste.
7. Os cenários usarem contas sintéticas e identificadores únicos. Não usar contas corporativas ou dados pessoais reais.
8. A aplicação usar uma base local descartável ou backup. A migração V2 marca contas existentes como não verificadas e revoga sessões refresh existentes; não a executar contra base de produção ou cópia local com dados que não possam ser alterados.
9. Migrações e build/testes automatizados do commit candidato tiverem passado antes do teste manual.

Se alguma pré-condição local faltar, registrar **Bloqueado** com o impedimento; não apontar a coleção para um ambiente remoto como alternativa.

## 4. Ambiente e variáveis do Postman

Usar uma coleção sem credenciais nem códigos persistidos em exemplos. A coleção preparada está em [req-auth-009.postman_collection.json](./qa/req-auth-009.postman_collection.json), com `baseUrl` em `http://localhost:8080` e pré-request que cancela chamadas para hosts não locais. Execute os requests somente contra a API local e não rode testes de falha/limite contra contas reais.

Para capturar mensagens sem enviá-las à empresa ou à Internet, configurar um SMTP sink local. Exemplo com Mailpit: SMTP em `localhost:1025` e interface de inspeção em `http://localhost:8025`. Ajustar as propriedades SMTP da aplicação local para esse sink sem autenticação/TLS, conforme a configuração do Mailpit instalado. Não usar SMTP corporativo ou credenciais reais. Se o sink local não estiver disponível, cenários que exigem receber código ficam **Bloqueados**.

### Preparação local no Windows

1. Criar/selecionar uma base PostgreSQL local descartável, por exemplo `meeting_assistant_qa_local`. Não apontar `DB_URL` para servidor remoto. A aplicação executará as migrações Flyway; a migração V2 revoga refresh sessions existentes e marca usuários existentes como não verificados.
2. Iniciar um capturador SMTP apenas local (ex.: Mailpit) com SMTP em `localhost:1025` e interface em `localhost:8025`. Confirmar que o serviço não está configurado como relay SMTP externo.
3. Na mesma janela PowerShell em que iniciar a API, configurar host/porta e desativar auth/TLS apenas para conectar ao capturador local:

```powershell
$env:SPRING_MAIL_HOST = "localhost"
$env:SPRING_MAIL_PORT = "1025"
$env:SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH = "false"
$env:SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE = "false"
$env:SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_REQUIRED = "false"
```

Configurar também as credenciais do PostgreSQL local, `JWT_SECRET`, `VERIFICATION_CODE_PEPPER` e `VERIFICATION_EMAIL_FROM` conforme o README. Usar chaves locais aleatórias distintas para JWT e pepper; não colar seus valores em Postman, documentação ou evidências. As variáveis de ambiente valem apenas para aquela janela de PowerShell.

4. Iniciar a API local na porta `8080`, importar a coleção e confirmar que nenhuma variável de ambiente Postman está sobrescrevendo `baseUrl` com um host remoto.
5. Abrir o painel do SMTP sink local para ler o código da conta sintética. Não usar inbox corporativa, SMTP corporativo ou serviço de e-mail em nuvem para estes testes.
6. Conectar o cliente SQL a `localhost` e à base local com usuário read-only. Não usar um usuário SQL de produção ou apontar para qualquer host diferente de localhost.

| Variável | Uso | Proteção |
| --- | --- | --- |
| `baseUrl` | `http://localhost:8080` | Valor local definido na coleção; não sobrescrever com URL remota |
| `testEmail` | E-mail sintético em `telefonica.com`, por exemplo `qa-<id>@telefonica.com` | O envio deve ser capturado pelo SMTP sink local; nunca usar mailbox corporativa real |
| `testPassword` | Senha exclusiva e descartável do teste | Secret/local variable; nunca exportar coleção com valor preenchido |
| `verificationCode` | Código recebido no sink de e-mail | Secret/local variable; nunca registrar em console, relatório ou screenshot |
| `refreshToken` | Token retornado após confirmação e login, quando aplicável | Secret/local variable; limpar ao encerrar |
| `requestId` | ID de correlação retornado pela API, se disponível | Pode ser incluído na evidência se não contiver dado pessoal |

Não usar scripts de Postman que imprimam valores de request/response, senha, código ou token no Postman Console. Remover variáveis secretas e limpar contas/sessões de teste usando o mecanismo aprovado ao final.

## 5. Contratos e exemplos Postman

Contrato atual do repositório:

| Operacao | Metodo e caminho | Sucesso esperado | Falha relevante |
| --- | --- | --- | --- |
| Cadastro | `POST /api/v1/auth/register` | `202 Accepted`, `PENDING_VERIFICATION`, sem tokens | Dominio/senha invalidos: `400`; duplicidade: resposta uniforme `202` |
| Login | `POST /api/v1/auth/login` | `200 OK` somente apos verificar | Conta pendente/credencial invalida: `401` |
| Confirmacao | `POST /api/v1/auth/verification/confirm` | `204 No Content` | Codigo invalido, expirado ou consumido: `400` generico |
| Reenvio | `POST /api/v1/auth/verification/resend` | `202 Accepted` com resposta uniforme, inclusive cooldown/conta ausente/verificada | Validacao do corpo: `400` |
| Refresh | `POST /api/v1/auth/refresh` | `200 OK` para sessao ativa de conta verificada | Conta pendente, token invalido ou revogado: `401` |

Use variaveis locais/secretas `baseUrl`, `testEmail`, `testPassword` e `verificationCode`. Nao exporte valores preenchidos; nao adicione scripts que imprimam corpos, codigos, senhas ou tokens no Postman Console.

**Cadastro pendente**

```http
POST {{baseUrl}}/api/v1/auth/register
Content-Type: application/json

{"email":"{{testEmail}}","password":"{{testPassword}}"}
```

Esperar `202`; validar que o corpo nao contem `accessToken`, `refreshToken` ou codigo.

**Login antes de confirmar**

```http
POST {{baseUrl}}/api/v1/auth/login
Content-Type: application/json

{"email":"{{testEmail}}","password":"{{testPassword}}"}
```

Esperar `401`.

**Confirmacao**

```http
POST {{baseUrl}}/api/v1/auth/verification/confirm
Content-Type: application/json

{"email":"{{testEmail}}","code":"{{verificationCode}}"}
```

Obter o valor somente da caixa/sink de teste autorizado e manter a variavel local/secret. Esperar `204` para codigo vigente e `400` para invalido/expirado/reutilizado.

**Reenvio**

```http
POST {{baseUrl}}/api/v1/auth/verification/resend
Content-Type: application/json

{"email":"{{testEmail}}"}
```

Esperar `202`, sem indicar se houve envio. Login depois da confirmacao deve retornar `200`; manter tokens somente em variaveis locais secretas e nunca em exportacoes ou evidencias.

Verifique também mensagens de erro seguras, comportamento contra enumeração, ausência de tokens no cadastro pendente e ausência de código/detalhes do provedor nas respostas. Confirme que a aplicação associa o código ao e-mail canônico e que o cliente não pode confirmar desafio de outra conta.

Não usar o fluxo manual como substituto dos testes automatizados ou da validação PostgreSQL.

## 6. Matriz de cenários Postman

Os status e contratos estão descritos na seção 5. Uma resposta HTTP 2xx não é suficiente se o estado persistido ou o comportamento de acesso estiver incorreto.

| ID | Cenário | Preparação/ação | Resultado esperado |
| --- | --- | --- | --- |
| API-01 | Cadastro elegível | E-mail sintético `@telefonica.com` e senha que cumpra REQ-AUTH-007 | Cadastro aceito como pendente; nenhum access/refresh token; uma mensagem de verificação endereçada ao e-mail de teste |
| API-02 | Domínio externo | Tentar cadastro com domínio público não corporativo | Rejeição; nenhuma conta elegível ou mensagem enviada |
| API-03 | Subdomínio/parecido | Tentar `@sub.telefonica.com` e domínio parecido | Rejeição conforme domínio exato; nenhuma mensagem |
| API-04 | Variação de caixa | E-mail `@Telefonica.com` | Aceitação conforme normalização já aprovada; estado pendente e endereço canônico consistente |
| API-05 | E-mail duplicado | Repetir cadastro para mesma identidade canônica | Sem duplicar conta; resposta não deve revelar existência de conta de modo diferencial |
| API-06 | Senha fraca | Omitir individualmente maiúscula, minúscula, dígito, caractere especial ou mínimo de tamanho | Rejeição; nenhum usuário/desafio novo e nenhuma mensagem |
| API-07 | Senha no limite BCrypt | Testar limite de 72 bytes UTF-8 e 73 bytes, incluindo caracteres multibyte | Limite permitido conforme REQ-AUTH-007; acima rejeitado sem truncamento e sem persistência de conta |
| API-08 | Login antes da confirmação | Usar credenciais corretas da conta pendente | Nenhum token emitido; acesso negado com resposta que não permita enumeração |
| API-09 | Refresh antes da confirmação | Usar fixture de refresh session associada a conta pendente | Renovação negada com `401`; a sessão/família é revogada |
| API-10 | Código correto | Obter código pelo canal de teste e confirmar antes de 5 minutos | Confirmação aceita uma única vez; conta passa a verificada |
| API-11 | Código errado | Submeter código incorreto | Confirmação negada; conta permanece pendente; tentativa contabilizada conforme limite aprovado |
| API-12 | Expiração | Usar código após 5 minutos da emissão; incluir limite exato quando o relógio do teste permitir | Código expirado é negado; conta permanece pendente |
| API-13 | Reenvio antes do cooldown | Pedir reenvio antes de 30 segundos | Não ocorre novo envio; resposta permanece `202` e uniforme |
| API-14 | Reenvio após cooldown | Pedir reenvio a partir de 30 segundos, respeitando o limite de 5 envios/60 minutos | Reenvio permitido para conta pendente; resposta `202` |
| API-15 | Código anterior após reenvio | Após reenvio, testar código anterior e novo código | Código anterior é negado; apenas o desafio novo permanece ativo |
| API-16 | Reutilização | Reutilizar código já confirmado | Negado; conta continua verificada e não regressa a pendente |
| API-17 | Conta verificada | Fazer login normal e consultar rota protegida permitida | Tokens são emitidos conforme contrato; autorização e papéis não são ampliados pela verificação |
| API-18 | Falha de entrega | Parar o SMTP sink local ou iniciar a aplicação com uma porta local sem listener | Conta não fica verificada nem recebe acesso; falha é recuperável e observável sem dado sensível |
| API-19 | Limite de tentativas/envios | Exceder 5 tentativas por desafio e 5 envios por conta em 60 minutos | Novas tentativas/envios são limitados; não há bypass por reenvio ou concorrência |
| API-20 | Conta preexistente | Usar cópia descartável de banco local anterior à migração V2 | Comportamento corresponde exatamente à decisão de transição aprovada; tokens antigos não contornam a política |
| API-21 | Não enumeração | Comparar cadastro duplicado, reenvio para conta inexistente, verificada e pendente | Respostas externas não revelam existência/estado além do necessário para o fluxo aprovado |
| API-22 | Não vazamento | Inspecionar respostas, Postman Console, logs acessíveis ao QA e relatórios | Nenhum código bruto, senha, token, hash sensível ou segredo de provedor aparece |

### Ordem recomendada da execução

1. API-02 a API-07: validar elegibilidade sem criar fixtures indesejadas.
2. API-01: criar conta sintética pendente e guardar o identificador retornado.
3. API-08, API-11, API-12 e API-13: comprovar bloqueios antes de confirmar.
4. API-14 e API-15: validar reenvio e política de código anterior.
5. API-10, API-16 e API-17: confirmar, rejeitar replay e validar acesso posterior.
6. API-18 a API-22: testar falhas, limites, migração, enumeração e exposição de dados.
7. Limpar fixtures pelo procedimento aprovado e arquivar evidências redigidas.

## 7. Verificações SQL seguras

### 7.1 Princípios obrigatórios

- As consultas prontas e o relatorio desta execucao estao em [req-auth-009-queries.sql](./qa/req-auth-009-queries.sql) e [req-auth-009-report.md](./qa/req-auth-009-report.md).
- Executar somente no PostgreSQL local, com usuário SQL de leitura.
- Usar transação explicitamente read-only quando o banco suportar:

```sql
BEGIN TRANSACTION READ ONLY;
-- consultas aprovadas
ROLLBACK;
```

- Nunca executar `INSERT`, `UPDATE`, `DELETE`, DDL, funções que alterem estado ou scripts de limpeza por esta coleção.
- Filtrar por `user_id`/identificador sintético retornado pelo fluxo, não por uma busca ampla de pessoas.
- Selecionar somente identificador sintético, estado, `created_at`, `expires_at`, `consumed_at`/equivalentes e metadados aprovados.
- Não selecionar `password_hash`, código, hash do código, refresh token, token hash, conteúdo de e-mail ou segredo do provedor.
- Usar o schema aplicado pelas migracoes V1/V2: `users(id, email_verified, email_verified_at, created_at)`, `email_verification_challenges(user_id, status, created_at, sent_at, expires_at, consumed_at, invalidated_at, failed_attempts)` e `refresh_sessions(id, user_id, created_at, expires_at, revoked_at)`. Nunca selecionar `password_hash`, `code_hash` ou `token_hash`.

### 7.2 Consultas read-only para o schema V2

As consultas a seguir correspondem ao schema V2; executar somente após confirmar que a migracao foi aplicada no PostgreSQL local. Substituir o parametro bind pelo mecanismo do cliente SQL, sem inserir valor de codigo/token. Nao incluir colunas de codigo ou hash secreto no `SELECT`.

**Estado de verificação da conta**

```sql
SELECT id, email_verified, email_verified_at, created_at
FROM users
WHERE id = :test_user_id;
```

`email_verified` e `email_verified_at` sao as colunas da migracao V2.

**Metadados do desafio sem material secreto**

```sql
SELECT user_id, status, created_at, sent_at, expires_at, consumed_at, invalidated_at, failed_attempts
FROM email_verification_challenges
WHERE user_id = :test_user_id
ORDER BY created_at DESC;
```

`email_verification_challenges` e os campos acima correspondem a V2. `:test_user_id` e um parametro de bind; nao interpolar texto livre na consulta. Nunca selecionar `code_hash`.

**Sessões relacionadas ao usuário sem selecionar tokens**

```sql
SELECT id, user_id, created_at, expires_at, revoked_at
FROM refresh_sessions
WHERE user_id = :test_user_id
ORDER BY created_at DESC;
```

Esta consulta usa colunas existentes no schema inicial e não seleciona `token_hash`. Interpretar o resultado segundo a decisão aprovada para sessões existentes.

### 7.3 O que a evidência SQL deve demonstrar

- Após cadastro: uma conta de teste em estado pendente e metadados coerentes com a solicitação de verificação.
- Antes da confirmação: nenhuma data de confirmação e nenhuma evidência de emissão de nova sessão para o cadastro pendente.
- Após código válido: estado confirmado e timestamp compatível com a execução.
- Após código inválido/expirado/reutilizado: estado da conta permanece inalterado; contadores/timestamps de tentativa só quando aprovados.
- Após reenvio: timestamps e estado dos desafios obedecem cooldown e invalidação definidos.
- Falha de e-mail: nenhuma conta marcada como confirmada; registro técnico de falha sem conteúdo do código.
- Sessões antigas: revogação/aceitação conforme decisão documentada; não concluir apenas pela resposta HTTP.

## 8. Evidências e relatório

Manter um relatório por execução com:

- commit/versão testada, ambiente, data/hora UTC, executor e versão da coleção Postman;
- referência da migração/schema usado;
- ID do cenário, resultado (Aprovado/Reprovado/Bloqueado), status HTTP observado e resultado semântico;
- identificador sintético da conta e request/correlation ID, se disponível;
- evidências SQL redigidas, contendo somente colunas autorizadas;
- referência aos logs do provedor sem payload/código e ao resultado do teste de falha;
- defeitos abertos e decisão que bloqueia qualquer caso não executado.

Não anexar exportação Postman com variáveis secretas, screenshots com códigos/tokens, dumps de banco, corpos completos de e-mail nem logs contendo dados pessoais ou segredos. Armazenar artefatos somente no local aprovado para QA interno.

## 9. Critérios de aceite do REQ-AUTH-009

REQ-AUTH-009 pode ser marcado como concluído quando:

1. Todos os cenários aplicáveis API-01 a API-22 tiverem resultado registrado; casos bloqueados por decisão não contam como aprovados.
2. Os casos centrais cadastro pendente, login/refresh negados, código válido, inválido/expirado, reenvio antes/depois de 30 segundos e login após confirmação passarem.
3. As consultas SQL read-only comprovarem os estados e timestamps esperados usando somente campos permitidos e fixtures sintéticas.
4. Não houver exposição de código, senha, token, hash ou segredo em API, logs e evidências.
5. O contrato final da API e os nomes de schema consultados estiverem documentados e corresponderem ao commit testado.
6. Testes automatizados do mesmo commit passarem; o relatório deve distinguir testes executados nesta validação de resultados históricos/preexistentes.
7. Defeitos P0/P1 estiverem corrigidos e revalidados, ou explicitamente aceitos pelo responsável autorizado antes de qualquer piloto.
8. A coleção e o relatório forem revisados por QA/PO e guardados no repositório ou repositório de evidências interno aprovado, sem segredos.

## 10. Dependências para desenvolvimento

- Implementação de REQ-AUTH-008 disponível localmente, com migração aplicada em banco descartável.
- Decisões DEC-AUTH-008-A/B/C registradas; Microsoft Entra ID continua fora do escopo desta validação.
- Contratos de API e migração de banco aprovados.
- API e PostgreSQL locais, SMTP sink local e conexão SQL local read-only.
- Identificação do mecanismo autorizado para criar/remover fixtures sintéticas.

## 11. Instrução pronta para QA/desenvolvimento

> Execute a validação do requisito **REQ-AUTH-009** exclusivamente na máquina local, após REQ-AUTH-008 estar disponível localmente e as decisões de segurança correspondentes estarem aprovadas. Use a API em `localhost`, um PostgreSQL local descartável e um SMTP sink local sem relay externo. Entregue uma coleção Postman sem credenciais/códigos/tokens exportados, consultas SQL exclusivamente read-only ajustadas ao schema real e um relatório por cenário com commit testado, resultados, evidências redigidas e defeitos. Use somente contas sintéticas. Não execute mutações por SQL, não aponte ferramentas a ambientes remotos e não exponha senhas, hashes, códigos, tokens ou segredos em logs, console, screenshots ou artefatos. Se endpoints, schema, acesso ou decisões estiverem ausentes, marque os cenários afetados como bloqueados e reporte o impedimento; não declare o requisito concluído com base apenas em testes históricos.

## 12. Referências

- [Requisitos oficiais](./requisitos.md) - REQ-AUTH-008 e REQ-AUTH-009.
- [Especificação de implementação REQ-AUTH-008](./especificacao-req-auth-008.md).
- [Arquitetura das novas funcionalidades de acesso](./arquitetura-novas-features-acesso.md).
- [Análise e matriz de QA](./analise-qa.md).
- [Backlog priorizado](./backlog.md).
- [Decisões do projeto](./decisoes.md).
