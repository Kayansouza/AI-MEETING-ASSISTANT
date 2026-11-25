# Roadmap

## Marco 1 - Fundacao segura

Objetivo: estabelecer identidade, tenant e protecao de dados.

Entregas:

- Fechamento do isolamento por tenant.
- Provisionamento controlado de papeis privilegiados.
- Auditoria basica de autenticacao e autorizacao.
- Observabilidade minima com correlation ID.

Status: Em andamento.

## Marco 2 - Captura de reunioes

Objetivo: receber e armazenar reunioes e transcricoes com seguranca.

Entregas:

- Criacao de reunioes e participantes.
- Upload autorizado de transcricao.
- Persistencia de metadados, checksum e retencao.
- Estados iniciais de processamento.

Status: Planejado.

## Marco 3 - Geracao inteligente de atas

Objetivo: produzir atas rastreaveis a partir de transcricoes.

Entregas:

- Processamento assíncrono.
- Resposta estruturada da IA.
- Evidencias por trecho da transcricao.
- Retry, dead-letter e recuperacao manual.
- Logs sem dados sensiveis.

Status: Planejado.

## Marco 4 - Revisao e aprovacao

Objetivo: colocar humano no fluxo de qualidade.

Entregas:

- Revisao das informacoes geradas.
- Correcao com versionamento.
- Aprovação e exportacao.
- Auditoria da aprovacao.

Status: Planejado.

## Marco 5 - Operacao e escala

Objetivo: operar com confiabilidade, custo e isolamento.

Entregas:

- Dashboard operacional.
- Quotas por tenant.
- Busca textual.
- Busca semantica quando validada.
- Praticas de resiliencia e performance.
