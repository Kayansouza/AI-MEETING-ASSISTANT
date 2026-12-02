# Historias de Usuario

## HIS-AUTH-001 - Criar conta

Como usuario corporativo,
quero criar uma conta com e-mail e senha,
para acessar o ATA AI.

Criterios de aceite:

- Somente um e-mail do dominio corporativo exato `telefonica.com` pode iniciar o cadastro; por exemplo, `YamiSukehiro@telefonica.com`.
- A senha tem pelo menos 8 caracteres, incluindo maiuscula, minuscula, numero e caractere especial.
- Uma conta com e-mail novo e criada com papel `USER` em estado pendente de verificacao.
- O sistema envia um codigo de verificacao ao e-mail cadastrado.
- E-mail em formato diferente do canonico nao gera duplicidade.
- Uma conta existente nao pode ser criada novamente.
- O segredo da senha nao e exposto em resposta ou log.
- A conta nao pode entrar na automacao antes de confirmar o e-mail.

Estado: Planejado; o cadastro atual ainda nao aplica estas regras.

## HIS-AUTH-002 - Entrar no sistema

Como usuario cadastrado,
quero autenticar com minhas credenciais,
para obter acesso ao sistema.

Criterios de aceite:

- Credenciais validas retornam access token e refresh token.
- Somente contas com e-mail confirmado podem autenticar.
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

## HIS-AUTH-005 - Confirmar e-mail

Como usuario que acabou de se cadastrar,
quero confirmar o codigo enviado ao meu e-mail corporativo,
para liberar o acesso a automacao.

Criterios de aceite:

- O codigo e enviado ao e-mail corporativo cadastrado.
- Um codigo valido e confirmado dentro de 5 minutos verifica a conta.
- Codigo expirado ou invalido nao libera acesso.
- O usuario pode solicitar reenvio depois de 30 segundos do envio anterior.
- Antes da confirmacao, login e acesso aos recursos da automacao sao negados.

Estado: Planejado.
## HIS-AUTH-006 - Validar cadastro e verificacao da API

Como responsavel pela validacao,
quero testar os fluxos da API com Postman e conferir o estado no banco com SQL,
para confirmar o comportamento de cadastro e verificacao antes da entrega.

Criterios de aceite:

- A colecao de chamadas cobre cadastro valido e rejeicoes de dominio e senha.
- A colecao cobre envio, confirmacao, expiracao e intervalo de reenvio.
- O login de conta ainda nao verificada e rejeitado.
- O comportamento para contas e sessoes existentes segue a decisao de migracao aprovada.
- Consultas SQL confirmam o estado da conta sem revelar senha ou codigo de verificacao.

Estado: Planejado.

## HIS-MEETING-003 - Conduzir reuniao individual com automacao ativa

Como usuario que conduz uma reuniao sozinho,
quero iniciar a automacao para que ela acompanhe e analise o conteudo capturado durante a sessao,
para receber anotacoes e um detalhamento ao terminar a reuniao.

Critérios de aceite iniciais:

- O usuario inicia explicitamente a sessao de reuniao com a automacao ativada.
- Enquanto a sessao estiver ativa, o sistema registra/anota o conteudo que a fonte de captura suportada efetivamente fornecer.
- Ao encerrar a sessao, o sistema apresenta um detalhamento baseado no conteudo capturado para revisao do usuario.
- Falhas ou intervalos sem captura sao indicados; o sistema nao inventa conteudo para preencher lacunas.
- O resultado permanece um rascunho revisavel e nao e tratado como ata aprovada automaticamente.
- O teste manual do Product Owner sera feito localmente, em uma reuniao individual, depois que a funcionalidade estiver disponivel.

Estado: Requisito informado; captura, fontes suportadas, controles de sessao, privacidade e criterio de conclusao ainda precisam de detalhamento.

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

## HIS-MEETING-002 - Criar reuniao para o piloto

Como participante autorizado da equipe piloto,
quero registrar uma reuniao e seus participantes,
para organizar a transcricao e a ata no contexto correto.

Criterios de aceite:

- A reuniao e vinculada a equipe/tenant autorizado.
- O usuario pode informar titulo e data e associar participantes.
- A API valida campos obrigatorios e rejeita dados invalidos.
- Usuario sem permissao ou de outra equipe nao consegue consultar ou alterar a reuniao.

Estado: Planejado.

## HIS-MINUTES-002 - Acompanhar geracao do rascunho

Como participante da reuniao,
quero acompanhar o estado do processamento e consultar o rascunho gerado,
para saber quando posso revisar a ata.

Criterios de aceite:

- A solicitacao recebe identificador e estado consultavel.
- Estados de processamento e falha sao apresentados sem expor dados sensiveis.
- O rascunho e disponibilizado somente depois da validacao do resultado.
- Somente usuarios autorizados da equipe podem consultar o processamento e o rascunho.

Estado: Planejado.

## HIS-MINUTES-003 - Editar e versionar ata

Como revisor autorizado,
quero corrigir o rascunho e manter versoes anteriores,
para aprovar uma ata confiavel sem perder historico.

Criterios de aceite:

- Alteracoes do revisor criam nova versao rastreavel.
- A versao anterior permanece disponivel a usuarios autorizados.
- Itens gerados apresentam evidencias da transcricao ou indicacao explicita de ausencia/incerteza.
- A ata nao e considerada aprovada ate acao explicita de usuario autorizado.

Estado: Planejado.

## HIS-MINUTES-004 - Exportar ata aprovada

Como membro autorizado da equipe,
quero exportar uma ata aprovada,
para distribui-la conforme o processo interno definido.

Criterios de aceite:

- Somente ata aprovada pode ser exportada pelo fluxo padrao.
- O formato e o canal habilitados estao aprovados para o piloto.
- A exportacao respeita permissao e escopo da equipe.
- A acao e registrada conforme a politica de auditoria.

Estado: Planejado.

## HIS-MINUTES-005 - Acessar recursos da equipe e distribuir atas

Como Gerente, Gestor, especialista ou diretor autorizado,
quero acessar os recursos de negocio da minha equipe/tenant e escolher destinatarios para distribuir uma ata/minuta quantas vezes forem necessarias,
para que a equipe possa consultar o documento e eu possa reenviar quando preciso.

Criterios de aceite:

- O usuario autorizado tem acesso aos recursos de negocio somente dentro da propria equipe/tenant.
- O usuario pode selecionar os destinatarios de cada envio.
- O usuario pode enviar novamente a mesma ata/minuta sem limite funcional de reenvios.
- Cada envio fica registrado sem substituir ou apagar registros anteriores.
- O sistema nao concede acesso a recursos de outros tenants nem administracao global por causa deste acesso gerencial.
- O acesso so pode ser concedido depois de aprovado o mapeamento dos cargos para os papeis/permissoes do sistema.

Estado: Requisito informado; mapeamento de papeis, escopo de destinatarios, canal de distribuicao e permissao para distribuir rascunhos pendentes. Nao implementado.
