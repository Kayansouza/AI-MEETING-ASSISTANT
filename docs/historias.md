# Historias de Usuario

## HIS-AUTH-001 - Criar conta

Como usuario corporativo,
quero criar uma conta com e-mail e senha,
para acessar o ATA AI.

Criterios de aceite:

- Uma conta com e-mail novo e criado com papel `USER`.
- E-mail em formato diferente do canonico nao gera duplicidade.
- Uma conta existente nao pode ser criada novamente.
- O segredo da senha nao e exposto em resposta ou log.

## HIS-AUTH-002 - Entrar no sistema

Como usuario cadastrado,
quero autenticar com minhas credenciais,
para obter acesso ao sistema.

Criterios de aceite:

- Credenciais validas retornam access token e refresh token.
- O access token possui duracao curta.
- Credenciais invalidas nao distinguem e-mail inexistente de senha incorreta.

## HIS-AUTH-003 - Renovar acesso

Como usuario autenticado,
quero renovar meu acesso sem informar a senha novamente,
para manter minha sessao.

Criterios de aceite:

- Refresh token valido gera novo par de tokens.
- Refresh token reutilizado revoga sua familia.
- Refresh expirado ou revogado e rejeitado.

## HIS-AUTH-004 - Encerrar sessao

Como usuario autenticado,
quero encerrar minha sessao,
para impedir uso posterior do refresh token.

Criterios de aceite:

- Logout revoga o refresh token informado.
- O access token ja emitido pode expirar normalmente.

## HIS-MEETING-001 - Submeter transcricao

Como usuario de uma organizacao,
quero enviar a transcricao de uma reuniao,
para iniciar a geracao da ata.

Criterios de aceite:

- A operacao pertence ao tenant correto.
- A transcricao possui tamanho e formato permitidos.
- A solicitacao recebe um identificador de processamento.
- Retries nao criam processamentos duplicados.

Estado: Pendente.

## HIS-MINUTES-001 - Revisar ata gerada

Como gestor,
quero revisar os dados gerados pela IA,
para corrigir erros antes da aprovacao.

Criterios de aceite:

- Cada informacao apresenta evidencias da transcricao.
- O usuario pode corrigir cada versao.
- A versao anterior permanece consultavel.
- A aprovacao gera registro de auditoria.

Estado: Pendente.
