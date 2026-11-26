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
