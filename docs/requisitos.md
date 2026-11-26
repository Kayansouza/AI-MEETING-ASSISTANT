# Requisitos

## Requisitos implementados

### REQ-AUTH-001 - Cadastro de conta (comportamento atual)

A implementacao atual permite criar uma conta por meio do endpoint de cadastro com e-mail e senha.

Regras:

- O e-mail deve ser normalizado antes da persistencia.
- Somente o dominio exato `telefonica.com` e aceito; a comparacao nao diferencia maiusculas de minusculas.
- A conta criada recebe exclusivamente o papel `USER`.
- E-mail duplicado deve ser rejeitado.
- A senha deve ter ao menos 8 caracteres, com maiuscula, minuscula, numero e caractere especial.
- Senhas acima de 72 bytes UTF-8 devem ser rejeitadas, sem truncamento.

Estado: Implementado.

### REQ-AUTH-002 - Login

A implementacao atual autentica e-mail e senha e retorna tokens de acesso e renovacao. O requisito de verificar o e-mail antes de liberar o acesso esta especificado separadamente em REQ-AUTH-008 e ainda nao foi implementado.

Regras:

- Credenciais invalidas devem produzir erro generico de autenticacao.
- O acesso deve expirar em 15 minutos.
- O refresh token deve expirar em 30 dias.
- A conta desativada nao pode autenticar.

Estado: Implementado.

### REQ-AUTH-003 - Renovacao de sessao

O sistema deve renovar uma sessao por meio de um refresh token valido e ativo.

Regras:

- Um refresh token usado deve ser revogado.
- A nova sessao deve permanecer na mesma familia de tokens.
- O mesmo refresh token nao pode ser usado duas vezes com sucesso.
- A reutilizacao detectada revoga toda a familia.

Estado: Implementado.

### REQ-AUTH-004 - Logout

O sistema deve revogar o refresh token fornecido pelo usuario.

Estado: Implementado.

### REQ-AUTH-005 - Autorizacao por papeis

O sistema deve proteger rotas por autenticacao e papeis.

Regras:

- Rotas diferentes de autenticaçao exigem autenticacao.
- `/api/v1/admin/**` exige `ADMIN`.
- `/api/v1/manager/**` permite `ADMIN` ou `MANAGER`.
- Cadastro publico nao pode atribuir `ADMIN` ou `MANAGER`.

Estado: Implementado.

> O dominio corporativo e a politica de senha estao implementados no cadastro e login. A confirmacao de e-mail antes de liberar acesso permanece pendente em REQ-AUTH-008.

### REQ-AUTH-006 - Exigir e-mail do domínio corporativo

O cadastro e o login aceitam somente enderecos cujo dominio seja exatamente `telefonica.com`, por exemplo `YamiSukehiro@telefonica.com`.

Regras:

- E-mails de outros dominios devem ser rejeitados.
- Aliases e subdominios nao estao incluidos; somente `telefonica.com` e aceito.
- A comparacao do dominio nao diferencia maiusculas de minusculas.
- A validacao deve examinar a parte apos `@`, sem aceitar dominio por correspondencia de substring.

Estado: Implementado no cadastro, login, renovacao e validacao dos JWTs. A transicao operacional das contas existentes continua sujeita a decisao.

### REQ-AUTH-007 - Exigir senha com complexidade minima

O sistema deve exigir senha com pelo menos 8 caracteres, incluindo ao menos uma letra maiuscula, uma letra minuscula, um numero e um caractere especial.

Senhas com mais de 72 bytes em UTF-8 sao rejeitadas no cadastro, sem truncamento. No login, valores acima do limite recebem erro generico de credenciais invalidas antes de serem comparados pelo BCrypt. Letras maiusculas/minusculas e digitos Unicode sao aceitos; caractere especial e qualquer caractere nao branco que nao seja letra nem digito.

Estado: Implementado.

### REQ-AUTH-008 - Confirmar e-mail antes de liberar acesso

O sistema deve enviar um codigo de verificacao ao e-mail corporativo informado e exigir sua confirmacao antes de liberar o acesso a automacao.

Regras confirmadas:

- O codigo expira 5 minutos apos o envio.
- Um novo envio pode ser solicitado depois de 30 segundos.
- Conta sem e-mail confirmado nao pode autenticar nem acessar a automacao.

Ainda precisa ser definido: tamanho/formato do codigo, limite de tentativas, limite de reenvios, comportamento para codigo anterior apos reenvio, armazenamento seguro do codigo, comportamento quando o envio de e-mail falhar e tratamento de contas/sessoes existentes na ativacao da regra.

Estado: Planejado.

### REQ-AUTH-009 - Validar fluxo da API com Postman e SQL

O fluxo de cadastro e verificacao deve ser validado por chamadas de API no Postman e consultas SQL ao banco para conferir o estado persistido da conta.

Regras:

- Validar cadastro permitido e rejeicoes de dominio e senha.
- Validar envio, prazo de validade, reenvio e confirmacao do codigo.
- Validar que conta nao confirmada nao consegue autenticar.
- Consultas SQL devem verificar estado e metadados sem expor senha, codigo ou segredo.

Estado: Planejado.

## Requisitos planejados

| ID | Requisito | Prioridade |
| --- | --- | --- |
| REQ-AUTH-008 | Confirmar e-mail com codigo de 5 minutos e intervalo de reenvio de 30 segundos antes do acesso | P0 |
| REQ-AUTH-009 | Validar fluxo de cadastro e verificacao via Postman e SQL | P0 |
| REQ-TENANT-001 | Vincular usuarios e recursos a tenants | P0 |
| REQ-MEETING-001 | Criar reunioes e participantes | P0 |
| REQ-MEETING-002 | Receber transcricoes por upload seguro | P0 |
| REQ-MINUTES-001 | Processar transcricoes por IA de forma assincrona | P0 |
| REQ-MINUTES-002 | Validar e rastrear evidencias das informacoes geradas | P0 |
| REQ-MINUTES-003 | Permitir revisao humana e versionamento | P0 |
| REQ-MINUTES-004 | Aprovar e exportar atas | P1 |
| REQ-AUDIT-001 | Registrar eventos sensiveis e operacionais | P1 |
| REQ-DASH-001 | Exibir indicadores por tenant | P1 |
| REQ-SEARCH-001 | Pesquisar atas e evidencias dentro do tenant | P2 |
