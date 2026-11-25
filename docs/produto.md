# Visao do Produto

## Nome

ATA AI

## Proposito

Automatizar a producao de atas corporativas a partir de transcricoes de reunioes, preservando rastreabilidade das evidencias e permitindo revisao humana antes da aprovacao.

## Usuarios prioritarios

- Usuarios corporativos que participam de reunioes.
- Gestores que revisam e aprovam atas.
- Administradores que gerenciam organizacoes e acessos.
- Operadores que monitoram processamentos e falhas.

## Proposta de valor

- Reduzir o tempo de elaboracao de atas.
- Padronizar decisoes, riscos e itens de acao.
- Manter a origem de cada informacao em relacao ao trecho da transcricao.
- Permitir correcao e versionamento sem perder historico.
- Isolar dados e resultados por tenant.

## Escopo atual

O sistema atual oferece cadastro de usuario, autenticacao estateless com JWT, refresh token rotativo e autorizacao por papel. A arquitetura foi preparada como monolito modular, com separacao por contextos de negocio.

## Contextos de negocio

| Contexto | Responsabilidade |
| --- | --- |
| Identity | Contas, autenticacao, sessao e autorizacao |
| Organization | Tenant, plano, quotas e membros |
| Meeting | Reunioes, participantes e transcricoes |
| Minutes | Processamento por IA, versoes, revisao e aprovacao |
| Dashboard | Indicadores e resumos |
| Search | Recuperacao semantica e textual |
| Audit | Registro de eventos de seguranca e negocio |
| Shared | Primitivos tecnicos comuns |
