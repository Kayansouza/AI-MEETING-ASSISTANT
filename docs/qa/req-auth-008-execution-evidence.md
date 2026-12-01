# Evidencias de execucao - REQ-AUTH-008

## Escopo registrado

O codigo, a migracao, os testes e os exemplos seguros foram atualizados no repositorio. Esta nota registra somente os comandos realmente tentados nesta sessao; nao declara o requisito concluido.

## Comandos

| Comando | Resultado |
| --- | --- |
| `mvn -q "-Dtest=EmailVerificationServiceTest,AuthFlowIntegrationTest" test` | Bloqueado antes de iniciar: PowerShell informa que `mvn` nao e reconhecido. Nenhum teste foi executado. |
| `Get-Command java, javac, mvn, docker, psql -ErrorAction SilentlyContinue` | Nenhum destes executaveis foi encontrado no PATH. |
| Busca por `**/mvnw*` no workspace | Nenhum Maven wrapper foi encontrado. |
| `git diff --check` | Passou sem erros de whitespace. |

## Evidencia pendente

- Comando direcionado para executar quando o toolchain estiver disponivel:
  `mvn -q "-Dtest=EmailVerificationServiceTest,EmailVerificationMigrationTest,AuthFlowIntegrationTest" test`.
- Compilar e executar testes unitarios, de integracao HTTP e da migracao quando Java e Maven estiverem disponiveis.
- Executar a migracao V2 e os testes de locking/concorrencia em PostgreSQL real; H2 nao substitui essa evidencia.
- Executar os cenarios manuais Postman/SQL de [especificacao-req-auth-009.md](../especificacao-req-auth-009.md) em QA isolado.
- Revisar logs, respostas e estado persistido no ambiente autorizado, sem registrar codigo, senha, token, hash ou segredo.

