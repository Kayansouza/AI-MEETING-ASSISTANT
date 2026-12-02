# Feedback e Validacoes

## FB-004 - Restricao de acesso e verificacao de usuario

Origem: solicitacao do usuario, 26/11/2026.

Feedback e requisitos informados:

- O acesso a automacao deve aceitar exclusivamente e-mails do dominio corporativo exato `telefonica.com` (ex.: `YamiSukehiro@telefonica.com`); outros dominios nao sao permitidos.
- A senha deve ter pelo menos 8 caracteres, com maiuscula, minuscula, numero e caractere especial.
- O usuario deve confirmar um codigo recebido por e-mail antes de acessar.
- O codigo expira em 5 minutos e o reenvio fica disponivel apos 30 segundos.
- A API sera validada com Postman e SQL.

Acao: registrados nos requisitos, historias, regras de negocio e backlog. Detalhes de protecao contra tentativas e reenvios excessivos ainda precisam ser definidos.

## FB-005 - Validacao local com reuniao individual e automacao ativa

Origem: Product Owner, 02/12/2026.

Feedback e requisito de validacao:

- Os testes manuais serao executados pelo proprio Product Owner na maquina local.
- O cenario futuro de produto e o usuario iniciar uma reuniao sozinho e manter a automacao ativada durante a reuniao.
- Enquanto a sessao estiver ativa, a automacao deve analisar o conteudo que estiver sendo capturado e registrar anotacoes.
- Ao terminar a reuniao, deve apresentar um detalhamento do que foi capturado/analisado, para revisao do usuario.
- Este cenario ainda nao foi executado e depende de a funcionalidade de captura/anotacao estar implementada localmente.

Acao: registrado como requisito e cenario de validacao do piloto em REQ-MEETING-003, HIS-MEETING-003 e BL-PILOT-005. Antes da implementacao, detalhar como a captura inicia/termina, quais fontes de audio/conteudo sao suportadas, como falhas de captura serao indicadas e quais avisos/controles de privacidade sao necessarios. Nao interpretar este feedback como autorizacao para gravacao invisivel ou em segundo plano fora da reuniao iniciada pelo usuario.

## FB-006 - Acesso gerencial e distribuicao de atas

Origem: Product Owner.

Feedback e requisitos informados:

- Gerente, Gestor, especialista e diretor devem ter acesso total aos recursos da propria equipe/tenant, sem acesso global a outros tenants.
- Esses usuarios podem escolher os destinatarios e distribuir atas/minutas quantas vezes forem necessarias, sem limite funcional de reenvios.
- Cada envio deve ser registrado.

Acao: registrado em REQ-MINUTES-005, HIS-MINUTES-005, regras de negocio e backlog. Antes do desenvolvimento, definir como esses cargos correspondem aos papeis/permissoes do sistema e detalhar o escopo dos destinatarios e o canal de distribuicao. A regra nao esta confirmada como implementada.

## FB-007 - Prazo para piloto testado

Origem: Product Owner, 02/12/2026.

Feedback e direcao de prazo:

- O ATA AI deve ter um piloto executado e testado ate janeiro de 2027; o dia exato nao foi informado.
- O escopo minimo confirmado para esse marco e o fluxo principal: envio de transcricao, geracao da ata, revisao humana e aprovacao.
- A reuniao individual com automacao ativa durante a sessao (REQ-MEETING-003) nao faz parte do escopo minimo deste marco e continua como demanda separada.

Acao: registrado como marco P0 em BL-PILOT-006 e DEC-019, com evidencias de teste e resultado do gate como condicoes para declarar a entrega concluida. O prazo nao significa que o piloto ja esteja pronto, implantado ou testado.

## FB-001 - Seguranca da sessao

Origem: validacao tecnica interna.

Feedback:

- Fluxo de login, refresh e revogacao precisa continuar coberto por testes.
- Reutilizacao de refresh token deve ser verificada continuamente.

Acao: manter e ampliar testes de autenticacao.

## FB-002 - Privacidade de tenant

Origem: requisito de projeto interno.

Feedback:

- Tenant nao pode depender somente de um cabecalho enviado pelo cliente.
- Testes de isolamento devem cobrir API, worker, busca e exportacao.

Acao: introduzir tenant na definicao antes da implementacao das reunioes.

## FB-003 - Qualidade das atas

Origem: proposta de produto.

Feedback:

- Texto gerado pela IA nao pode parecer definitivo sem revisao humana.
- Evidencias e proveniencia sao necessarias para confianca.

Acao: tornar revisao humana, evidencias e versionamento requisitos P0.
