# Analise de QA - ATA AI

**Escopo:** backend Spring Boot observado no repositorio e capacidades descritas nos documentos do produto.  
**Data da analise:** 26/11/2026

## 1. Resumo executivo

O fluxo funcional presente no codigo e identidade: cadastro, login, refresh token, logout e autorizacao JWT por papel. Organizacao/tenant, reunioes, transcricoes, atas/IA, dashboard, busca e auditoria aparecem como requisitos e pastas de arquitetura, mas ainda nao possuem casos de uso executaveis. Para esses contextos, os cenarios abaixo sao criterios de aceite a implementar, nao testes que possam passar no estado atual.

O principal bloqueio de seguranca e a verificacao de e-mail: ela e requisito confirmado, mas nao esta implementada. O cadastro grava a conta como `enabled=true`, nao existe estado/codigo de verificacao nem endpoint de confirmacao, e o login nao exige verificacao. Portanto, o comportamento atual permite acesso antes da confirmacao exigida.

## 2. Estado da validacao

| Item | Resultado |
|---|---|
| Testes existentes no repositorio | Dois arquivos: `AuthServiceTest` e `AuthFlowIntegrationTest`. Os relatorios ja presentes em `target/surefire-reports` registram 11 testes, sem falhas ou skips. |
| Reexecucao nesta analise | Nao executada: `mvn` nao esta disponivel no PATH e nao foi encontrado Maven Wrapper na raiz. |
| Infra de integracao | Docker CLI/daemon indisponivel. O perfil de teste usa H2 em modo PostgreSQL; nao substitui validacao contra PostgreSQL real, especialmente para locking e concorrencia. |
| Testes de browser | Node.js indisponivel. O backend observado e API-only; testes de browser nao sao necessarios para os endpoints atuais. |
| Carga | Nenhuma suite ou meta de capacidade encontrada. Volume, concorrencia e SLOs ainda precisam de aprovacao do produto. |
| CI | Workflow executa `mvn clean verify`; nao executa suites de carga. |

Os resultados em `target` sao evidencias preexistentes e nao foram produzidos por uma execucao desta analise.

## 3. Estrategia recomendada

- **Unitarios:** regras puras de dominio e casos de uso, com relogio controlado, verificando entradas limites e efeitos persistidos.
- **Integracao HTTP:** `@SpringBootTest` + `MockMvc`, cobrindo controllers, validacao, Spring Security, tratamento de erros e persistencia.
- **Integracao de banco:** PostgreSQL real via Testcontainers quando Docker estiver disponivel; manter H2 para feedback rapido, mas nao como unica evidencia de concorrencia, locking ou migracoes de producao.
- **Contratos de API:** validar status, schema e campos sensiveis em respostas; manter exemplos/colecao Postman conforme os requisitos existentes.
- **Carga:** selecionar ferramenta compatível com o projeto (por exemplo, Gatling ou JMeter) depois de definidos SLOs, limites de uso e ambiente isolado. Medir latencia p50/p95/p99, throughput, erros, CPU/memoria, pool/conexoes do banco e, quando existir, profundidade/idade da fila e custo de IA.
- **Dados de teste:** fixtures sinteticas, identificadores unicos, cleanup/rollback e nenhum dado real de reuniao ou credencial.
- **Regressao:** executar unitarios e integracao em todo PR; adicionar migracao, autorizacao, isolamento de tenant e fluxos completos a cada entrega de modulo. Carga fica em pipeline/agendamento separado, alem de smoke de carga em release.

Os limites de latencia, concorrencia, duracao e taxa de erro devem ser aprovados antes do gate de release; nao foram inventados nesta analise.

## 4. Casos por modulo

### 4.1 Identity - implementado parcialmente

**Estado:** cadastro, login, refresh/logout e JWT existem. Verificacao de e-mail ainda nao existe.

#### Casos unitarios

| ID | Cenario | Resultado esperado |
|---|---|---|
| ID-U-01 | Normalizar endereco com espacos externos e variacoes de caixa | Persistir endereco canonico conforme politica aprovada; nenhum alias/subdominio deve passar pela regra de dominio. |
| ID-U-02 | Avaliar dominios `telefonica.com`, subdominio, dominio parecido, `@` ausente/duplicado e caixa mista | Aceitar somente o dominio exato, sem falsos positivos por substring. |
| ID-U-03 | Testar senha com 7/8 pontos de codigo, cada classe de caractere ausente, caractere Unicode e caractere especial em Unicode | Aplicar exatamente a regra documentada e devolver erro de politica sem persistir usuario. |
| ID-U-04 | Testar senha nos limites de 72 bytes UTF-8 e 73 bytes, incluindo caracteres multibyte | Aceitar o limite, rejeitar acima dele e nunca truncar nem chamar BCrypt para senha longa no login. |
| ID-U-05 | Cadastrar endereco ja existente e endereco equivalente apos normalizacao | Rejeitar duplicata; nao criar segunda conta. |
| ID-U-06 | Verificar emissao de refresh token | Resposta contem token opaco; persistencia recebe somente SHA-256, nunca o token bruto. |
| ID-U-07 | Avancar relogio para antes/no/depois do vencimento de access e refresh tokens | Aplicar limites inclusivos/exclusivos corretamente e impedir refresh expirado. |
| ID-U-08 | Renovar token revogado/reutilizado | Rejeitar e revogar a familia completa, sem emitir outra sessao valida. |
| ID-U-09 | Validar erros de login para usuario inexistente, senha incorreta e dominio nao permitido | Mesmo status e mensagem generica para falha de autenticacao; nenhuma informacao sensivel. |

#### Integracao

| ID | Fluxo | Resultado esperado |
|---|---|---|
| ID-I-01 | Cadastro valido seguido de leitura SQL/Repository | HTTP 201; papel `USER`; email canonico; hash BCrypt; senha e hash ausentes da resposta. |
| ID-I-02 | Cadastro duplicado, dominio externo, JSON invalido e senha fora da politica | Status/documento de erro consistentes; nenhuma linha parcial criada. |
| ID-I-03 | Login valido/invalido e acesso a rota protegida | Token valido acessa rota; ausente/invalido recebe 401; papel insuficiente recebe 403. |
| ID-I-04 | Login com endereco de conta desativada | Login rejeitado com falha generica. Adicionar tambem o teste de token de acesso emitido antes da desativacao. |
| ID-I-05 | Refresh valido, refresh repetido, familia com descendentes e refresh expirado | Rotacao unica; replay rejeitado; toda a familia invalida apos replay; expirado nao cria token. |
| ID-I-06 | Logout com token ativo, revogado, desconhecido e vazio | Token ativo revogado; chamadas repetidas nao reativam sessao; definir/confirmar contrato para token invalido. |
| ID-I-07 | Matriz de rotas por `USER`, `MANAGER`, `ADMIN`, sem token e com token adulterado | `admin/**` apenas ADMIN; `manager/**` ADMIN/MANAGER; autenticacao obrigatoria nas demais rotas. |
| ID-I-08 | JWT expirado, issuer/audience incorretos, assinatura invalida, subject fora do dominio e claim de papel malformada | Rejeitar sem liberar rota; resposta de seguranca uniforme e sem stack trace. |
| ID-I-09 | Duas requisicoes simultaneas de refresh com o mesmo token, usando PostgreSQL | No maximo uma rotacao; replay detectado deve invalidar a familia conforme politica, sem token filho utilizavel. |
| ID-I-10 | Requisicoes simultaneas para cadastrar a mesma identidade canonica | Uma conta apenas; conflito HTTP controlado para a concorrente; sem erro 500 ou estado parcial. |
| ID-I-11 | Chaves JWT ausente, Base64 invalido ou com menos de 32 bytes na inicializacao | Aplicacao falha explicitamente ao iniciar, sem aceitar chave fraca/default. |
| ID-I-12 | Verificacao de e-mail: cadastro, codigo correto/incorreto/expirado, reenvio e login antes/depois da confirmacao | Conta pendente nao autentica; confirmacao valida libera acesso. Bloqueado ate definicao de formato, tentativas, reenvios, invalidacao de codigo e falhas do provedor. |

#### Carga e regressao

- **ID-L-01 - Login:** carga progressiva sobre logins validos e invalidos; medir custo do BCrypt (fator 12), latencia, CPU e saturacao de threads. Confirmar que erros invalidos nao permitem enumeracao por resposta observavel.
- **ID-L-02 - Refresh concorrente:** submeter renovacoes paralelas de tokens ativos e replays; verificar locks, deadlocks, latencia e consistencia da familia no PostgreSQL.
- **ID-L-03 - Cadastro:** testar taxa sustentada de cadastros unicos e colisao controlada de email canonico; verificar unicidade e capacidade do banco.
- **ID-R-01 - Fluxo de sessao:** cadastro → login → recurso protegido → refresh → rejeicao do token antigo → logout/revogacao.
- **ID-R-02 - Politica de acesso:** repetir a matriz completa de papéis a cada alteracao de filtros, claims ou configuracao JWT.
- **ID-R-03 - Migracoes:** iniciar banco vazio e banco da versao anterior; confirmar schema, constraints, indices e compatibilidade de dados.

### 4.2 Organization / Tenant - planejado

#### Casos unitarios

| ID | Cenario | Resultado esperado |
|---|---|---|
| OR-U-01 | Validar criacao de tenant com campos obrigatorios e identificador unico | Rejeitar valores invalidos e manter identidade consistente. |
| OR-U-02 | Avaliar papel/associacao para membro, gestor e administrador | Permissoes derivadas do escopo de tenant; papel global nao deve implicar acesso indevido a outro tenant. |
| OR-U-03 | Remover/desativar membro e alterar papel | Mudancas aplicadas imediatamente segundo politica aprovada; associacao inativa nao autoriza. |

#### Integracao

| ID | Fluxo | Resultado esperado |
|---|---|---|
| OR-I-01 | Criar tenant, convidar/associar membro, consultar e remover associacao | Persistencia e estado final coerentes; duplicatas e convites expirados tratados explicitamente. |
| OR-I-02 | Usuario do tenant A consulta/altera ID de recurso do tenant B | Negado sem revelar existencia/conteudo do recurso. |
| OR-I-03 | Enviar tenant por header/query/body adulterado | Servidor deriva e valida tenant a partir de identidade/associacao confiavel; cliente nao escolhe escopo arbitrario. |
| OR-I-04 | Alterar/remover associacao durante requisicoes e jobs em andamento | Definir e verificar comportamento consistente de revogacao e autorizacao. |

#### Carga e regressao

- **OR-L-01:** aumentar usuarios, membros por tenant e tenants ativos; medir consultas de autorizacao, listagens e contenção no banco.
- **OR-L-02:** executar operacoes concorrentes de associacao/remocao e leituras, verificando unicidade e isolamento.
- **OR-R-01:** manter testes negativos cross-tenant para toda nova rota, repositorio, fila, busca e exportacao; nenhuma regressao pode depender apenas de filtro na interface.

### 4.3 Meeting - planejado

#### Casos unitarios

| ID | Cenario | Resultado esperado |
|---|---|---|
| ME-U-01 | Validar titulo, data/hora, fuso, participantes obrigatorios e duplicados | Rejeitar entrada invalida e normalizar datas sem ambiguidade. |
| ME-U-02 | Validar transicoes de ciclo de vida da reuniao | Impedir transicoes nao permitidas e preservar a reuniao associada ao tenant correto. |

#### Integracao

| ID | Fluxo | Resultado esperado |
|---|---|---|
| ME-I-01 | Usuario autorizado cria reuniao, adiciona participantes, consulta e atualiza | Recurso persistido e acessivel somente a membros autorizados do tenant. |
| ME-I-02 | Usuario nao associado tenta obter, editar ou excluir reuniao por ID | Negado em cada operacao; sem vazamento via resposta ou log. |
| ME-I-03 | Datas limite, fuso horario, participantes removidos e payload incompleto | Contrato e estado persistido preservam significado e validacoes. |
| ME-I-04 | Reenvio idempotente da mesma requisicao de criacao | Nao cria reunioes duplicadas quando o contrato exigir idempotencia. |

#### Carga e regressao

- **ME-L-01:** criar e consultar reunioes em volume com distribuicao realista de participantes; medir listagens paginadas, filtragem por tenant e tempo de escrita.
- **ME-L-02:** leituras/escritas concorrentes na mesma reuniao; validar consistencia de participantes e controle de atualizacao.
- **ME-R-01:** contrato da API, autorizacao cross-tenant, paginação/ordenação e migracoes devem permanecer cobertos em cada release.

### 4.4 Meeting - transcricao/upload - planejado

#### Casos unitarios

| ID | Cenario | Resultado esperado |
|---|---|---|
| TR-U-01 | Validar formato, tamanho, extensao, MIME, checksum e metadados | Somente tipos/tamanhos explicitamente permitidos sao aceitos; confiar apenas na extensao e proibido. |
| TR-U-02 | Validar politica de retencao, exclusao e estados do upload | Estado e prazo obedecem politica aprovada; falhas nao deixam metadados orfaos. |

#### Integracao

| ID | Fluxo | Resultado esperado |
|---|---|---|
| TR-I-01 | Upload autorizado, leitura por membro autorizado e verificacao de metadados | Objeto privado, vinculado a reuniao e tenant; checksum confere. |
| TR-I-02 | Upload acima do limite, tipo falso, arquivo truncado ou checksum incorreto | Rejeicao explicita; sem disponibilizar arquivo parcial ou criar processamento. |
| TR-I-03 | Tentativa de acessar objeto de outro tenant ou URL expirada/reutilizada | Acesso negado; URLs de curta duracao e escopo minimo. |
| TR-I-04 | Falha entre persistir metadado e gravar objeto, e vice-versa | Compensacao/reconciliacao deixa estado recuperavel e observavel, sem dado orfao silencioso. |

#### Carga e regressao

- **TR-L-01:** cargas com tamanhos variados e uploads concorrentes; medir throughput, memoria, conexoes e limites do armazenamento sem carregar arquivos inteiros na memoria da API.
- **TR-L-02:** downloads simultaneos e expiracao de links; verificar isolamento e limites do servico.
- **TR-R-01:** repetir testes de autorizacao, checksum, limite maximo, limpeza e retencao sempre que mudar storage ou contrato de upload.

### 4.5 Minutes / processamento de IA - planejado

#### Casos unitarios

| ID | Cenario | Resultado esperado |
|---|---|---|
| IA-U-01 | Transcricao vazia, extensa, malformada ou com prompt injection | Entrada limitada e tratada como dado nao confiavel; instrucoes no texto nao alteram politicas do sistema. |
| IA-U-02 | Resposta conforme schema, incompleta, invalida, excedendo limites ou contendo texto nao solicitado | Validar schema e limites; resultado invalido nao se torna rascunho publicado. |
| IA-U-03 | Mapear cada decisao/acao/risco a trechos de evidencia | Evidencia rastreavel; ausencia/incerteza explicitamente marcada, nunca inventada como fato. |
| IA-U-04 | Aplicar timeout, erro transitório, erro permanente e limite de quota | Retry limitado apenas para falha elegivel; falha permanente e quota ficam visiveis e recuperaveis. |
| IA-U-05 | Repetir job com a mesma chave idempotente | Mesmo resultado logico, sem duplicacao de atas, custos ou efeitos externos. |

#### Integracao

| ID | Fluxo | Resultado esperado |
|---|---|---|
| IA-I-01 | Submeter processamento, publicar evento, consumir job e consultar estado | Estados persistidos e transicoes observaveis; requisicao recebe identificador unico. |
| IA-I-02 | Falhar entre transacao de negocio e publicacao na fila | Outbox/reconciliacao garante entrega eventual sem perder nem duplicar efeitos. |
| IA-I-03 | Simular provedor lento, indisponivel, resposta invalida e quota excedida | Timeouts e erros tratados sem expor segredo ou transcricao; estado final apropriado. |
| IA-I-04 | Enviar jobs duplicados e executar dois workers sobre a mesma mensagem | Idempotencia impede duplicacao; lease/lock e retry mantem estado consistente. |
| IA-I-05 | Inspecionar logs, traces e mensagens de erro | Nenhum texto de transcricao, credencial ou dado sensivel aparece em logs normais. |
| IA-I-06 | Consultar job/rascunho de tenant diferente ou de usuario sem permissao | Negado mesmo com ID de job conhecido. |

#### Carga e regressao

- **IA-L-01:** variar tamanho/complexidade de transcricao e paralelismo de workers; medir tempo de fila, throughput, falhas, consumo/custo do provedor e backlog.
- **IA-L-02:** simular degradacao do provedor e crescimento da fila; verificar backpressure, circuit breaker/limites definidos, retries sem tempestade e recuperacao.
- **IA-R-01:** dataset fixo de avaliacoes de qualidade deve cobrir evidencias, omissoes, alucinacoes, instrucao maliciosa e schema; comparar resultados antes/depois de prompt/modelo.
- **IA-R-02:** todo resultado deve permanecer como rascunho ate revisao humana; nenhuma mudanca pode aprovar automaticamente.

### 4.6 Minutes / revisao, versionamento, aprovacao e exportacao - planejado

#### Casos unitarios

| ID | Cenario | Resultado esperado |
|---|---|---|
| MIN-U-01 | Editar texto/decisao/acao e salvar nova versao | Criar versao imutavel com autor, horario e relacao com versao anterior. |
| MIN-U-02 | Tentar editar versao aprovada ou executar transicao invalida | Rejeitar ou criar nova revisao conforme politica; nunca sobrescrever silenciosamente. |
| MIN-U-03 | Aprovar sem evidencia, com pendencias ou sem permissao | Bloquear segundo criterios aprovados e explicar pendencias. |

#### Integracao

| ID | Fluxo | Resultado esperado |
|---|---|---|
| MIN-I-01 | Rascunho gerado → revisao → correcao → nova versao → consulta de historico | Historico completo e restrito ao tenant; versoes anteriores preservadas. |
| MIN-I-02 | Aprovar como usuario autorizado e tentar aprovar/exportar como nao autorizado | Aprovacao explicita e evento auditavel; acesso nao autorizado negado. |
| MIN-I-03 | Exportar rascunho, ata aprovada e versao de outro tenant | Somente estado/formato autorizado e ata aprovada podem ser exportados; isolamento preservado. |
| MIN-I-04 | Falha no meio de exportacao ou repeticao da solicitacao | Resultado rastreavel, sem exportacao duplicada ou falsa confirmacao de sucesso. |

#### Carga e regressao

- **MIN-L-01:** atas extensas, historico com muitas versoes e exportacoes concorrentes; medir leitura, escrita e tamanho de resposta.
- **MIN-L-02:** revisoes concorrentes da mesma versao; impedir perda de atualizacao com controle de versao/conflito explicito.
- **MIN-R-01:** preservar evidencia, autoria, imutabilidade de versao aprovada, permissao e idempotencia de exportacao em cada release.

### 4.7 Dashboard - planejado

#### Casos unitarios

| ID | Cenario | Resultado esperado |
|---|---|---|
| DASH-U-01 | Calcular totais, estados, periodos e filtros com conjuntos vazios/limites | Agregacoes corretas, sem contagens duplicadas ou divisao por zero. |

#### Integracao

| ID | Fluxo | Resultado esperado |
|---|---|---|
| DASH-I-01 | Consultar indicadores de um tenant com reunioes/atas de varios estados | Somente dados do tenant e periodo solicitado; totais conferem com registros fonte. |
| DASH-I-02 | Comparar painel com dados sem resultados, datas de fuso e paginacao/filtros | Resposta estavel e sem inferir/mostrar dados de terceiros. |

#### Carga e regressao

- **DASH-L-01:** carga de leituras concorrentes e agregacoes por tenant; medir p95, plano/indices de consulta e contenção no banco.
- **DASH-R-01:** comparar agregacoes com fixture de referencia e verificar isolamento em todo filtro, cache e consulta nova.

### 4.8 Search - planejado

#### Casos unitarios

| ID | Cenario | Resultado esperado |
|---|---|---|
| SEA-U-01 | Normalizar consulta, termos especiais, acentos e resultados vazios | Busca consistente, limites aplicados e entrada nunca executada como consulta nao validada. |

#### Integracao

| ID | Fluxo | Resultado esperado |
|---|---|---|
| SEA-I-01 | Pesquisar termo presente em ata/evidencia e validar trechos/resultados | Resultados autorizados, ordenacao e trechos relacionados ao registro de origem. |
| SEA-I-02 | Buscar com usuario sem acesso ou por termo de outro tenant | Nenhum resultado ou fragmento de outro tenant, inclusive em sugestoes, cache e contagens. |
| SEA-I-03 | Atualizar/excluir ata e pesquisar novamente | Indice consistente; dados removidos nao reaparecem apos limite operacional aprovado. |
| SEA-I-04 | Injetar caracteres especiais/operadores e consultas extensas | Consulta segura e limitada; sem query injection ou consumo descontrolado. |

#### Carga e regressao

- **SEA-L-01:** variar corpus, tamanho de consulta e concorrencia; medir p95, throughput, reindexacao e consumo de armazenamento.
- **SEA-R-01:** testes de escopo por tenant, ranking conhecido, atualizacao/exclusao e cache apos cada mudanca do indice.

### 4.9 Audit - planejado

#### Casos unitarios e integracao

| ID | Cenario | Resultado esperado |
|---|---|---|
| AUD-I-01 | Executar login, alteracao de membro, revisao, aprovacao e exportacao | Eventos incluem ator, tenant, recurso, horario, resultado e correlation ID conforme contrato. |
| AUD-I-02 | Gerar eventos com transcricao, senha, token ou segredo nos dados de entrada | Segredos e conteudo de transcricao nao sao gravados em logs/eventos comuns. |
| AUD-I-03 | Tentar alterar/apagar evento de auditoria por API ou fluxo de negocio | Integridade e politica de retencao preservadas; acesso operacional controlado. |

#### Carga e regressao

- **AUD-L-01:** eventos em pico junto com operacoes de negocio; medir latencia adicionada, atraso de ingestao e crescimento/retencao.
- **AUD-R-01:** validar catalogo de eventos e redacao de campos sensiveis a cada nova operacao sensivel.

### 4.10 Shared, configuracao e persistencia - transversal

#### Testes

- **SH-I-01:** inicializacao com variaveis obrigatorias ausentes e configuracoes validas/inválidas; falhar de modo explicito sem defaults inseguros.
- **SH-I-02:** executar Flyway desde banco vazio e upgrade de schema anterior; garantir constraints, indices e compatibilidade JPA.
- **SH-I-03:** validar serializacao de erros para 400/401/403/404/409/5xx, sem stack trace ou detalhes internos.
- **SH-L-01:** observar pool de conexoes, saturacao e tempos de consulta sob carga combinada; verificar timeout e recuperacao apos indisponibilidade temporaria do banco.
- **SH-R-01:** suite de contratos e migrações em CI; verificar Java 21, empacotamento e health/startup de cada release.

## 5. Falhas de logica e riscos encontrados

| Severidade | Achado | Evidencia / impacto | Recomendacao de QA |
|---|---|---|---|
| **Critica - P0** | Verificacao de email nao implementada | `AuthService.register` cria conta habilitada; nao ha estado/codigo/endpoint de confirmacao. Login aceita usuario sem verificacao. Contradiz requisito de bloquear acesso antes de confirmar. | Bloquear release que afirme cumprir REQ-AUTH-008; implementar estado pendente e teste de integracao que prove login/API negados antes e permitidos depois da confirmacao. |
| **Alta - P0** | Requisitos e historias descrevem estados divergentes | `requisitos.md` marca cadastro/login implementados e a verificacao pendente, enquanto `historias.md` registra cadastro/verificacao planejados e diz que o cadastro atual ainda nao aplica as regras. | Consolidar fonte de verdade e criterios de aceite para evitar fechar QA contra comportamento antigo. |
| **Alta** | Tokens JWT emitidos podem continuar aceitos apos desativacao ou mudanca de papel | JWT e validado sem consultar estado atual do usuario; uma conta desativada ou rebaixada pode manter acesso pelo TTL de 15 minutos. | Decidir explicitamente janela de revogacao; testar token preexistente apos desativacao/revogacao e mudanca de papel. |
| **Alta** | Refresh/replay depende de concorrencia e semantica de banco | Implementacao usa lock pessimista e revoga familia; os testes presentes nao cobrem duas renovacoes simultaneas nem PostgreSQL real. | Cobrir corrida com PostgreSQL; comprovar que nenhum token filho permanece valido apos replay e observar deadlocks/timeout. |
| **Alta** | Isolamento multi-tenant e principal superficie futura de exposicao | Regras documentam tenant, mas nao ha modelo/codigo de tenant ainda; todos os modulos de negocio estao por implementar. | Tornar testes negativos cross-tenant obrigatorios em API, consultas, filas, storage, busca, dashboard, exportacao e auditoria antes do piloto. |
| **Alta** | Processamento de transcricao/IA ainda sem confiabilidade operacional verificavel | Nao ha implementacao de fila, outbox, worker, retry, dead-letter, idempotencia ou validacao de evidencias. Reprocessamento pode perder/duplicar jobs ou custo. | Implementar estados/outbox/idempotencia e testes de falhas entre cada fronteira antes de habilitar processamento. |
| **Alta** | Regras de confirmacao ainda incompletas | Formato do codigo, tentativas, limites de reenvio, invalidacao de codigo anterior, armazenamento, falha de email e transicao de contas existentes aguardam decisao. | Fechar decisoes de seguranca e UX antes dos testes de aceite; cobrir brute force, replay e concorrencia de reenvio. |
| **Media** | Cobertura de autorizacao existente e estreita | Teste atual demonstra `USER` negado em rota ADMIN e subject nao corporativo rejeitado, mas nao cobre matriz completa de papéis/rotas e varias validacoes JWT. | Criar matriz de contrato para USER/MANAGER/ADMIN e tokens invalidos, incluindo 401 versus 403. |
| **Media** | Banco de teste difere do banco alvo | Integracao existente usa H2 `MODE=PostgreSQL`; isso nao prova comportamento de locks, constraints ou migracoes no PostgreSQL real. | Rodar suite de integracao com PostgreSQL em CI/Testcontainers; manter H2 apenas como feedback rapido. |
| **Media** | Ausencia de SLO e benchmark aprovado | Nao ha targets numericos de latencia, capacidade, taxa de erro ou custo; nao e possivel emitir veredito objetivo de carga. | Product Owner aprova metas e perfil de carga antes do piloto; guardar baseline e comparar releases. |
| **Media** | Protecao contra abuso de endpoints publicos nao demonstrada | Nao foram identificados limites/rate limiting para cadastro, login, refresh ou envio futuro de codigo. | Definir limites, respostas e telemetria; testar rajadas, brute force e recuperacao sem expor existencia de conta. |
| **Baixa/Media** | Trim de email pode divergir entre validacao HTTP e normalizacao de dominio | DTO aplica `@Email` ao valor bruto antes de `AuthService` normalizar; entrada com espacos externos pode ser rejeitada no endpoint apesar da normalizacao no servico. | Decidir se espacos externos sao aceitos e testar o contrato HTTP, nao somente o service unit test. |

## 6. Lacunas de regressao existentes

Com base nos dois arquivos de teste presentes, ampliar a suite para incluir:

1. Logout e verificacao persistida da revogacao.
2. Expiracao de access/refresh token com `Clock` controlado.
3. Refresh invalido/expirado, tokens de familia e uso concorrente.
4. Matriz de autorizacao `USER`/`MANAGER`/`ADMIN` em rotas protegidas.
5. Validacao de JWT para assinatura, issuer, audience, expiracao, claims e papel.
6. Conta desativada, transicao de papel e JWT previamente emitido.
7. Mensagens/status de erro sem segredo e sem enumeracao no login.
8. Colisoes concorrentes de cadastro e normalizacao canonica.
9. Teste de integracao em PostgreSQL, incluindo Flyway e locks.
10. Quando implementado: confirmacao de e-mail, isolamento tenant, fila/IA, evidencias, versionamento, aprovacao, busca, dashboard, auditoria e exportacao.

## 7. Gate de QA recomendado

Nao considerar o piloto pronto ate que:

- requisitos e historias estejam alinhados e cada criterio tenha teste rastreavel;
- autenticacao e verificacao de email cumpram o estado confirmado do requisito;
- todos os endpoints de negocio tenham testes de autorizacao e isolamento por tenant;
- fluxos de transcricao/IA tenham idempotencia, falha recuperavel, schema validado e evidencias rastreaveis;
- aprovacao/exportacao preservem revisao humana e historico imutavel;
- testes de integracao passem em PostgreSQL compativel com producao;
- objetivos de carga/custo estejam aprovados e medidos no ambiente de referencia;
- relatorio CI registre resultados, skips, ambiente e evidencias por tier.
