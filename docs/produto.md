# Visao do Produto

## Nome

ATA AI

## Proposito

Automatizar a producao de atas corporativas a partir de transcricoes de reunioes, preservando rastreabilidade das evidencias e permitindo revisao humana antes da aprovacao.

## Product Vision

Permitir que equipes corporativas transformem transcricoes de reunioes em atas consistentes, rastreaveis e revisaveis, reduzindo trabalho manual sem retirar do usuario a decisao final sobre o conteudo.

O primeiro uso sera um piloto controlado com uma unica equipe. A expansao para outras equipes dependera de evidencias de valor, qualidade, seguranca, privacidade e capacidade operacional. O business case e as metas propostas estao em [business-case-piloto.md](./business-case-piloto.md).

## Fases do produto

O roadmap possui quatro fases: **Fase 1 - MVP (em andamento)**, **Fase 2 - Escala interna**, **Fase 3 - Produto SaaS** e **Fase 4 - Enterprise**. A Fase 1 usa Spring Boot, PostgreSQL, Blob Storage, OpenAI e Entra ID; busca vetorial, dashboards complexos, microservicos e Service Bus ficam fora do MVP. O detalhamento e os gates estao em [roadmap.md](./roadmap.md).

## Problema e objetivos

O problema operacional ainda precisa ser validado com usuarios; a hipotese e que redacao, revisao, distribuicao e recuperacao de atas gerem esforco e dificultem rastreabilidade de decisoes e acoes.

Objetivos:

1. Medir se a geracao assistida reduz tempo ponta a ponta sem aumentar erros ou retrabalho.
2. Produzir rascunhos estruturados com evidencias revisaveis.
3. Manter revisao humana e historico de versoes.
4. Restringir dados e acesso a usuarios autorizados da equipe piloto.
5. Usar resultados do piloto para decidir a expansao.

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
