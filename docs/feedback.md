# Feedback e Validacoes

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
