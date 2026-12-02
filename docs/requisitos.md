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

A implementacao autentica e-mail e senha e retorna tokens de acesso e renovacao somente para contas verificadas.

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

> O dominio corporativo, a politica de senha e a verificacao obrigatoria de e-mail estao implementados no fluxo local. O aceite final ainda depende da validacao automatizada e operacional documentada em REQ-AUTH-009.

### REQ-AUTH-006 - Exigir e-mail do domínio corporativo

O cadastro e o login aceitam somente enderecos cujo dominio seja exatamente `telefonica.com`, por exemplo `YamiSukehiro@telefonica.com`.

Regras:

- E-mails de outros dominios devem ser rejeitados.
- Aliases e subdominios nao estao incluidos; somente `telefonica.com` e aceito.
- A comparacao do dominio nao diferencia maiusculas de minusculas.
- A validacao deve examinar a parte apos `@`, sem aceitar dominio por correspondencia de substring.

Estado: Implementado no cadastro, login, renovacao e validacao dos JWTs. A transicao das contas existentes esta definida em DEC-AUTH-008-C.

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
- Codigo numerico de 6 digitos; no maximo 5 tentativas por desafio e 5 envios por conta em 60 minutos.
- Um unico desafio pode estar ativo; o reenvio invalida o desafio anterior. A falha de entrega mantem a conta pendente e permite recuperacao por novo pedido apos o intervalo minimo.
- Contas preexistentes passam a nao verificadas; refresh sessions sao revogadas e JWTs anteriores sao rejeitados por nao conterem `email_verified=true`.
- O codigo e armazenado como HMAC-SHA256 com pepper configuravel; nunca e retornado pela API ou registrado pela aplicacao.
- Esta implementacao cobre somente identidade local; Microsoft Entra ID continua fora do escopo desta entrega e depende de DEC-017.

Estado: Implementacao no repositorio; aceite final pendente de execucao dos testes e validacao do REQ-AUTH-009.

### REQ-AUTH-009 - Validar fluxo da API com Postman e SQL

O fluxo de cadastro e verificacao deve ser validado por chamadas de API no Postman e consultas SQL ao banco para conferir o estado persistido da conta.

Regras:

- Validar cadastro permitido e rejeicoes de dominio e senha.
- Validar envio, prazo de validade, reenvio e confirmacao do codigo.
- Validar que conta nao confirmada nao consegue autenticar.
- Consultas SQL devem verificar estado e metadados sem expor senha, codigo ou segredo.

Estado: Planejado; o Product Owner executara a validacao manual na maquina local. A execucao ainda nao foi realizada.

### REQ-MEETING-003 - Analisar reuniao individual com automacao ativa

O usuario deve poder iniciar uma reuniao individual com a automacao ativada durante a sessao. Enquanto a sessao estiver ativa, o sistema deve analisar o conteudo capturado e registrar anotacoes; ao final, deve apresentar um detalhamento do material capturado para revisao do usuario.

Regras e criterios iniciais:

- A automacao deve estar associada a uma sessao de reuniao iniciada pelo usuario, sem pressupor captura continua fora dessa sessao.
- O resultado deve refletir somente o conteudo realmente capturado; periodos sem captura ou falhas devem ser identificados, nao preenchidos por inferencia.
- As anotacoes e o detalhamento devem ser apresentados como material sujeito a revisao humana, nao como registro automaticamente aprovado.
- O cenario de validacao informado e uma reuniao conduzida pelo proprio usuario, sozinho, com a automacao ativa durante a sessao.
- A captura de audio/conteudo, inicio/fim, pausa/retomada, formatos, estados de falha, armazenamento, retencao e controles/avisos de privacidade ainda precisam de especificacao antes da implementacao.

Estado: Requisito informado pelo Product Owner; especificacao funcional e tecnica pendente.

### REQ-MINUTES-005 - Acesso gerencial e distribuicao de atas

Gerentes, gestores, especialistas e diretores devem ter acesso total aos recursos de negocio da propria equipe/tenant e poder distribuir atas/minutas aos destinatarios que escolherem, sem limite funcional de reenvios.

Regras e criterios iniciais:

- O acesso fica restrito a equipe/tenant do usuario e nao concede acesso a outros tenants nem administracao global do sistema.
- Cada envio deve ser registrado e permitir identificar a ata/minuta e os destinatarios envolvidos.
- Um novo envio nao deve substituir ou apagar o historico dos envios anteriores.
- O mapeamento dos cargos para os papeis/permissoes atuais do sistema ainda precisa ser aprovado antes da implementacao.
- O escopo permitido dos destinatarios, o canal de distribuicao e se rascunhos podem ser distribuidos ainda precisam ser definidos.

Estado: Requisito de negocio informado; detalhamento de acesso e distribuicao pendente. Nao confirmado como implementado.

## Requisitos planejados

| ID | Requisito | Prioridade |
| --- | --- | --- |
| REQ-AUTH-009 | Validar fluxo de cadastro e verificacao via Postman e SQL | P0 |
| REQ-MEETING-003 | Analisar reuniao individual com automacao ativa e apresentar anotacoes/detalhamento ao final | P0; especificacao pendente |
| REQ-MINUTES-005 | Acesso gerencial restrito ao tenant e distribuicao repetida de atas com registro de cada envio | P0; detalhamento pendente |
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
