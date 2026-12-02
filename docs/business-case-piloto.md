# Business Case e Plano de Piloto

**Produto:** ATA AI  
**Status:** proposta inicial para validação com a equipe piloto  
**Estratégia informada pelo Product Owner:** iniciar com uma equipe em piloto e, após avaliação, expandir para outras equipes da empresa.
**Marco informado pelo Product Owner:** piloto do fluxo principal executado e testado até janeiro de 2027; dia exato pendente.

## 1. Resumo executivo

O ATA AI pretende apoiar a criação de atas corporativas a partir de transcrições de reuniões. A proposta é gerar um rascunho estruturado, com decisões e itens de ação rastreáveis às evidências da transcrição, para revisão humana antes de aprovação e distribuição.

O produto será validado inicialmente com uma única equipe. O piloto deve medir economia de tempo, qualidade do rascunho, adoção e segurança antes de qualquer expansão. Benefícios e metas numéricas deste documento são hipóteses para aprovação, não resultados medidos.

O marco minimo de janeiro de 2027 cobre o envio da transcricao, geracao da ata, revisao humana e aprovacao. A reuniao individual com automacao ativa durante a sessao (REQ-MEETING-003) permanece uma demanda separada e nao e pre-requisito deste marco. O piloto ainda nao esta confirmado como executado ou testado.

## 2. Problema atual

### Hipótese de problema operacional

A documentação existente descreve o objetivo de automatizar atas, mas não contém pesquisa com usuários nem comprovação de como as atas são produzidas hoje na empresa. Para orientar a descoberta, as hipóteses a validar são:

- Preparar, revisar e distribuir atas pode consumir tempo dos participantes e organizadores.
- Decisões e itens de ação podem ficar inconsistentes entre reuniões ou difíceis de localizar.
- A ligação entre uma conclusão da ata e o trecho que a originou pode não ser preservada.
- Acompanhamento e revisão podem depender de processos manuais.

Esses pontos devem ser confirmados com a equipe piloto antes de serem tratados como fatos ou usados em uma justificativa financeira.

### Situação técnica verificada

O repositório contém backend e fluxo básico de identidade/autenticação. Não foram confirmados endpoints funcionais para criar reuniões, enviar transcrições, gerar atas por IA, revisar versões ou exportar resultados. O piloto depende da construção dessas capacidades e não deve ser comunicado como produto já disponível.

## 3. Product Vision

Permitir que equipes corporativas transformem transcrições de reuniões em atas consistentes, rastreáveis e revisáveis, reduzindo trabalho manual sem retirar do usuário a decisão final sobre o conteúdo.

O ATA AI começa com um piloto controlado em uma equipe. A expansão para outras equipes depende de evidência de valor, qualidade, segurança, privacidade e capacidade operacional.

## 4. Objetivos do projeto

1. Validar com uma equipe se a geração assistida reduz o esforço de produção de atas.
2. Gerar rascunhos estruturados de resumo, decisões e itens de ação.
3. Preservar evidência que permita revisar a origem das informações geradas.
4. Exigir revisão humana antes da aprovação ou distribuição da ata.
5. Restringir acesso e dados aos usuários autorizados da equipe piloto.
6. Medir qualidade, adoção, tempo, custo e falhas durante o piloto.
7. Decidir, com critérios explícitos, se o produto deve ser ajustado, expandido ou interrompido.

## 5. Business case

### Benefícios esperados

- Menos tempo gasto para produzir e formatar uma primeira versão da ata.
- Maior consistência na apresentação de decisões e ações.
- Melhor rastreabilidade entre o conteúdo aprovado e a transcrição.
- Maior facilidade para revisar e recuperar atas após as reuniões.

Os benefícios são esperados, não medidos. O piloto estabelecerá a linha de base e verificará se ocorrem na prática.

### Custos e dependências a considerar

- Descoberta com a equipe, desenvolvimento, testes e suporte do piloto.
- Serviço de e-mail corporativo e operação do fluxo de verificação.
- Infraestrutura de aplicação, banco e armazenamento de transcrições.
- Consumo do provedor de IA, avaliação da qualidade e monitoramento.
- Revisão de privacidade, segurança, retenção e permissões.
- Treinamento e tempo de revisão humana dos rascunhos.

A escolha do provedor de nuvem, e-mail e IA ainda não deve ser considerada aprovada apenas por estar descrita em material arquitetural.

### Modelo de avaliação econômica

Não há dados de volume, custo/hora ou economia validados para calcular ROI. Coletar essas entradas antes de estimar retorno:

`Horas potencialmente economizadas = reuniões elegíveis × (tempo mediano atual - tempo mediano com ATA AI) / 60`

`Benefício bruto estimado = horas potencialmente economizadas × custo-hora carregado acordado`

`Benefício líquido estimado = benefício bruto - custos de infraestrutura, IA, e-mail, suporte e operação`

Comparar também qualidade e retrabalho: economia de tempo não é sucesso se houver aumento de erros, retrabalho ou risco de divulgação incorreta.

## 6. Stakeholders

Os papéis abaixo são propostos; nomes e responsáveis reais devem ser indicados pela organização.

| Stakeholder | Interesse / responsabilidade | Participação no piloto |
| --- | --- | --- |
| Sponsor de negócio | Patrocinar objetivo, equipe, orçamento e decisão de expansão | Aprova início, critérios de sucesso e decisão de saída |
| Product Owner | Manter problema, escopo, prioridades e critérios de aceite | Aceita requisitos e conduz decisões do produto |
| Líder da equipe piloto | Selecionar usuários e reuniões elegíveis; coordenar rotina | Responsável operacional do piloto |
| Participantes / autores de atas | Usar o fluxo e avaliar utilidade e esforço | Fornecem feedback e validam rascunhos |
| Revisores / gestores | Revisar, corrigir e aprovar atas | Avaliam qualidade e adequação do processo |
| Desenvolvimento | Construir e manter API, segurança e processamento | Responsável técnico por implementação e suporte |
| Segurança e privacidade | Avaliar acesso, dados, retenção e integrações externas | Aprova controles e tratamento de transcrições |
| Operações / suporte | Monitorar falhas, custos e incidentes | Apoia triagem, recuperação e operação |
| Dono dos dados / jurídico, se aplicável | Definir uso, retenção, consentimento e obrigações | Valida tratamento de reuniões e transcrições |

## 7. Personas iniciais

Personas são hipóteses baseadas nos papéis descritos no produto. Devem ser validadas em entrevistas com a equipe selecionada.

### Participante / autor da reunião

- Quer registrar o que foi decidido e quem fará cada ação.
- Precisa revisar se o resumo representa corretamente a conversa.
- Preocupação: gastar mais tempo corrigindo o sistema do que criando a ata manualmente.

### Revisor / gestor

- Quer verificar decisões, responsáveis, prazos e riscos antes da distribuição.
- Precisa de evidências e histórico de versões.
- Preocupação: uma conclusão incorreta ser tratada como aprovada.

### Administrador / responsável pelo piloto

- Quer permitir acesso apenas aos usuários corporativos autorizados.
- Precisa acompanhar convites, verificação de e-mail e suporte de acesso.
- Preocupação: contas indevidas, perda de acesso ou falta de rastreabilidade.

### Operador / suporte técnico

- Quer identificar falhas de upload e processamento e recuperar operações com segurança.
- Precisa de estado do processamento, métricas e logs sem conteúdo sensível.
- Preocupação: custos imprevisíveis, jobs presos e exposição de transcrições.

## 8. Fluxo AS-IS

### Fluxo operacional hipotético a confirmar

Os documentos atuais não descrevem o processo real da equipe. A hipótese abaixo serve apenas como roteiro de entrevista:

`Reunião ocorre -> alguém registra notas ou obtém transcrição -> responsável redige a ata manualmente -> participantes/revisor conferem -> correções são trocadas -> ata é distribuída e arquivada`

Perguntar à equipe: quem executa cada etapa, quais ferramentas são usadas, quanto tempo cada etapa leva, como decisões e ações são verificadas e onde ocorrem erros ou retrabalho.

### AS-IS técnico verificado

`Cliente -> API de autenticação -> cadastro/login/JWT/refresh -> PostgreSQL`

Cadastro, login, renovação de sessão e validação de JWT agora aceitam somente o domínio exato `telefonica.com`. O cadastro valida a política de senha e rejeita valores acima de 72 bytes UTF-8 sem truncamento. A confirmação de e-mail, reuniões, transcrições, IA, revisão e exportação ainda não foram implementadas.

## 9. Fluxo TO-BE do piloto

`Usuário corporativo elegível -> verifica e-mail e autentica -> cria ou seleciona reunião -> envia transcrição com segurança -> acompanha processamento -> recebe rascunho com evidências -> revisa e corrige -> aprova -> exporta ou distribui conforme política -> sistema registra eventos necessários`

Princípios do fluxo:

- A conta só acessa a automação depois de cumprir a verificação de e-mail definida.
- A transcrição e a ata são acessíveis somente a usuários autorizados da única equipe piloto.
- O rascunho da IA é explicitamente identificado como não aprovado.
- Falhas de processamento são visíveis, sem revelar dados sensíveis.
- A aprovação é uma ação humana rastreável.
- Antes da expansão para outras equipes, o isolamento entre equipes/tenants deve ser implementado e validado.

## 10. Escopo do MVP do piloto

### Incluído

- Backend Spring Boot e PostgreSQL.
- Autenticação corporativa por Microsoft Entra ID, condicionada à decisão sobre como substituir ou coexistir com a autenticação local e a confirmação de e-mail já requisitadas.
- Azure Blob Storage para transcrições e OpenAI para geração de rascunhos, sujeitos à aprovação de privacidade, segurança e configuração.
- Piloto limitado a uma equipe, com autorização que impeça outros usuários de acessar seus dados.
- Cadastro e consulta de reuniões.
- Submissão segura de transcrição e estado de processamento.
- Geração de rascunho de ata com resumo, decisões e itens de ação estruturados.
- Evidências para os itens gerados e indicação de incerteza quando aplicável.
- Revisão, correção, versionamento e aprovação humana.
- Exportação somente de ata aprovada, se o formato e canal forem definidos para o piloto.
- Logs e métricas operacionais sem conteúdo de transcrição.
- Avaliação com usuários, coleta de feedback e medição de linha de base.

### Fora do MVP, salvo decisão explícita

- Disponibilização para toda a empresa ou cadastro aberto.
- Busca vetorial e `pgvector`.
- Dashboards complexos.
- Microserviços, Azure Service Bus e múltiplos workers.
- Auditoria completa e notificações pelo Microsoft Teams.
- Redis, API Management, billing, planos e quotas SaaS.
- RLS obrigatório e banco dedicado por cliente.
- Azure OpenAI e retenção configurável por cliente.
- Integrações com calendários, videoconferência ou sistemas corporativos não aprovadas.
- Publicação automática de ata sem revisão humana.
- SLA empresarial e alta disponibilidade multi-região.

O cronograma e a distinção de escopo entre as quatro fases estão em [roadmap.md](./roadmap.md). As tecnologias da Fase 1 são a direção informada pelo Product Owner; Blob Storage, OpenAI e Entra ID ainda não estão confirmados como implementados no repositório.

## 11. Métricas de sucesso do piloto

Registrar a linha de base antes do piloto e aprovar metas com o sponsor e a equipe. Os valores abaixo são metas candidatas, não compromissos nem resultados existentes.

| Métrica | Como medir | Meta candidata para decisão |
| --- | --- | --- |
| Redução do tempo de produção | Mediana de minutos desde início da redação até ata pronta, comparando processo atual e piloto em reuniões comparáveis | Redução de pelo menos 30%, sem piora de qualidade |
| Adoção da equipe | Usuários convidados e provisionados que completam ao menos um fluxo / total de usuários convidados e provisionados | Pelo menos 80% até o encerramento |
| Utilidade do rascunho | Rascunhos avaliados como utilizáveis com apenas correções menores / rascunhos revisados | Pelo menos 80%, após definir rubrica |
| Rastreabilidade | Decisões e ações geradas com evidência revisável / total de decisões e ações geradas | 100% dos itens apresentados como factuais |
| Satisfação | Pesquisa pós-uso em escala de 1 a 5 | Média mínima candidata de 4 |
| Confiabilidade | Jobs válidos concluídos sem intervenção operacional / jobs válidos submetidos | Meta aprovada após medir volume e ambiente; reportar taxa e falhas |
| Segurança e privacidade | Incidentes críticos, acessos fora da equipe e exposição de dados | Zero incidente crítico e zero acesso indevido confirmado |
| Custo por reunião | Custo de infraestrutura, IA e operação / reuniões processadas | Medir e comparar com teto a ser aprovado |

### Critérios de saída do piloto

Antes do início, registrar número mínimo de reuniões/usuários e período de avaliação. Ao final:

- comparar métricas com linha de base e mostrar amostra e limitações;
- revisar erros graves, falsos responsáveis, decisões inventadas e vazamento de dados;
- obter aceite do sponsor, equipe piloto, produto, segurança e operação;
- decidir formalmente: expandir, estender o piloto, corrigir e repetir, ou interromper.

Não expandir apenas com base em satisfação; segurança, rastreabilidade e qualidade são gates obrigatórios.

### Evidencia obrigatoria para o marco de janeiro de 2027

- O fluxo principal do piloto foi executado com a equipe selecionada: transcricao enviada, ata gerada, revisada e aprovada.
- Os cenarios de teste acordados foram executados; resultados, falhas, evidencias e ambiente de teste foram registrados.
- O gate de QA de [analise-qa.md](./analise-qa.md) foi atendido; qualquer excecao a bloqueios criticos tem aprovacao formal dos responsaveis de produto e seguranca.
- O Product Owner e os responsaveis do gate registraram a decisao sobre o piloto; executar testes, por si so, nao significa aprovacao para expandir.
- O dia exato de janeiro e o tamanho minimo da amostra ainda precisam ser definidos.

## 12. Riscos iniciais

| Risco | Probabilidade / impacto inicial | Mitigação proposta | Responsável sugerido |
| --- | --- | --- | --- |
| A IA inventar ou omitir decisão, responsável ou prazo | Média / Alto | Evidências por item, revisão humana obrigatória, rubrica de qualidade e fluxo de correção | Produto e desenvolvimento |
| Transcrição conter dado pessoal ou confidencial não autorizado para processamento externo | Média / Alto | Revisar consentimento, classificação, retenção, provedor e região antes de enviar dados | Segurança / privacidade |
| Acesso entre equipes ou usuários indevidos | Média / Alto | Autorização no servidor, isolamento testado, menor privilégio e teste negativo antes do piloto | Desenvolvimento e segurança |
| Adoção baixa ou fluxo não refletir o processo real | Média / Médio | Entrevistas, co-design com equipe, treinamento e feedback frequente | Product Owner e líder piloto |
| Economia de tempo não compensar revisão e correções | Média / Alto | Medir tempo ponta a ponta e retrabalho, não apenas tempo de geração | Product Owner |
| Custo de modelo ou infraestrutura exceder expectativa | Média / Médio | Quotas, limites, medição por reunião e teto de custo aprovado | Sponsor e operações |
| Falhas de envio de e-mail bloquearem cadastro | Média / Médio | Definir provedor, retries, mensagens de erro, reenvio limitado e suporte | Desenvolvimento e operações |
| Escopo do piloto crescer antes de validar o essencial | Alta / Médio | Congelar MVP, registrar mudanças e exigir aprovação do Product Owner | Product Owner |
| O piloto começar sem dados de linha de base ou amostra suficiente | Média / Alto | Definir período, volume, responsáveis e método de medição antes do início | Sponsor e líder piloto |

Probabilidade e impacto são avaliações iniciais qualitativas e precisam ser revisadas pelo time responsável.

## 13. Priorização do backlog do piloto

Os IDs detalhados e estados oficiais permanecem no [backlog priorizado](./backlog.md). A tabela abaixo agrupa o caminho do MVP; prioridades são propostas.

| Prioridade | Entrega | Referência existente | Resultado necessário |
| --- | --- | --- | --- |
| P0 | Fechar decisões de código, e-mail e transição de contas existentes | NXT-033, NXT-037 | Regras de verificação e transição definidas |
| P0 | Implementar confirmação de e-mail antes do acesso | REQ-AUTH-008; NXT-034 | Apenas conta corporativa verificada acessa automação |
| P0 | Validar autenticação com Postman e estado seguro no banco | REQ-AUTH-009; NXT-035 | Cenários positivos e negativos passam |
| P0 | Definir equipe piloto e autorização mínima | NXT-002, NXT-010, NXT-011 | Dados visíveis somente aos membros da equipe autorizada; testes entre equipes são gate antes da Fase 2 |
| P0 | Criar e consultar reunião | HIS-MEETING-002 | Reunião e participantes vinculados ao escopo piloto |
| P0 | Enviar transcrição e acompanhar processamento | HIS-MEETING-001, REQ-MEETING-002 | Upload privado, validação, estado e falha recuperável |
| P0 | Gerar rascunho estruturado com evidências | REQ-MINUTES-001, REQ-MINUTES-002 | Resultado validado e identificável como rascunho |
| P0 | Revisar, editar, versionar e aprovar ata | HIS-MINUTES-001, HIS-MINUTES-003 | Revisão humana e histórico preservado |
| P0 | Executar e testar o piloto do fluxo principal até janeiro de 2027 | BL-PILOT-006 | Cenários executados com resultados/evidências registrados e gate formalizado |
| P1 | Exportar ata aprovada | REQ-MINUTES-004 | Distribuição controlada no formato aprovado |
| P1 | Instrumentar métricas, feedback, suporte e custo | NXT-028 e métricas deste documento | Evidência suficiente para decisão de expansão |

## 14. Histórias e critérios de aceite

As histórias de usuário e seus critérios existentes ficam na [documentação de histórias](./historias.md); requisitos funcionais e não funcionais ficam em [requisitos.md](./requisitos.md). Histórias adicionais para completar o fluxo do piloto devem ser incluídas nesse catálogo, mantendo IDs únicos e rastreabilidade ao backlog.

Critérios transversais para aceitar qualquer história do MVP:

- O comportamento autorizado e os casos de rejeição estão descritos.
- Dados só são acessíveis a usuários da equipe piloto com permissão apropriada.
- Erros são visíveis e não simulam sucesso.
- Logs e respostas não revelam senhas, códigos, segredos ou conteúdo integral da transcrição.
- Testes automatizados cobrem regras e fronteiras relevantes.
- O fluxo da API pode ser exercitado no Postman; SQL de verificação não expõe segredos nem altera produção.
- O Product Owner aceita os critérios funcionais; segurança/privacidade aceita os controles aplicáveis.

## 15. Registro de decisões e hipóteses

O registro oficial permanece em [decisoes.md](./decisoes.md). Complementos deste business case:

| ID sugerido | Decisão / hipótese | Estado |
| --- | --- | --- |
| DEC-012 | Começar com piloto em uma única equipe e considerar expansão somente após critérios de saída | Direção informada pelo Product Owner |
| DEC-013 | Metas numéricas da tabela de sucesso são candidatas e devem ser aprovadas após linha de base | Proposta, não aprovada |
| DEC-014 | Roadmap de seis meses é relativo e condicionado a capacidade, decisões e gates | Proposta, não compromisso |
| DEC-015 | Fluxo operacional AS-IS descrito é hipótese até entrevistas com a equipe | Pendente de validação |
| DEC-016 | Adotar quatro fases; Fase 1 é o estágio atual | Direção informada pelo Product Owner |
| DEC-017 | Usar Entra ID na Fase 1 e reconciliar com autenticação local/verificação de e-mail | Tecnologia indicada; desenho de identidade pendente |
| DEC-019 | Executar e testar o fluxo principal do piloto até janeiro de 2027 | Direção informada pelo Product Owner; dia e amostra pendentes |

Decisões de infraestrutura, provedor de IA, consentimento, retenção, amostra mínima e critérios finais de expansão continuam sujeitas a aprovação e aos processos internos pertinentes.

A revisão humana antes da aprovação já consta como princípio do produto e deve permanecer obrigatória no MVP; não é uma nova decisão numerada neste registro.

## 16. Matriz de cobertura da documentação solicitada

| Item | Fonte atualizada ou criada |
| --- | --- |
| 1. Product Vision | [produto.md](./produto.md) e seção 3 deste documento |
| 2. Business Case | Seção 5 deste documento |
| 3. Problema atual | Seção 2 deste documento |
| 4. Objetivos | Seção 4 deste documento |
| 5. Métricas de sucesso | Seção 11 deste documento |
| 6. Stakeholders | Seção 6 deste documento |
| 7. Personas | Seção 7 deste documento |
| 8. Fluxo AS-IS | Seção 8 deste documento, com hipótese explicitamente marcada |
| 9. Fluxo TO-BE | Seção 9 deste documento |
| 10. MVP | Seção 10 deste documento |
| 11. Roadmap de seis meses | [roadmap.md](./roadmap.md) |
| 12. Backlog priorizado | [backlog.md](./backlog.md) e seção 13 deste documento |
| 13. Histórias de usuário | [historias.md](./historias.md) |
| 14. Critérios de aceite | [historias.md](./historias.md), [requisitos.md](./requisitos.md) e seção 14 deste documento |
| 15. Riscos do projeto | Seção 12 deste documento |
| 16. Registro de decisões | [decisoes.md](./decisoes.md) e seção 15 deste documento |
