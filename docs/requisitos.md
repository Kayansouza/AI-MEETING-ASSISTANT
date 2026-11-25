# Requisitos

## Requisitos implementados

### REQ-AUTH-001 - Cadastro publico

O sistema deve permitir o cadastro publico com e-mail e senha.

Regras:

- O e-mail deve ser normalizado antes da persistencia.
- A conta criada recebe exclusivamente o papel `USER`.
- E-mail duplicado deve ser rejeitado.
- A senha deve respeitar o limite suportado pelo algoritmo BCrypt.

Estado: Implementado.

### REQ-AUTH-002 - Login

O sistema deve autenticar e-mail e senha e retornar tokens de acesso e renovacao.

Regras:

- Credenciais invalidas devem produzir erro generico de autenticacao.
- O acesso deve expirar em 15 minutos.
- O refresh token deve expirar em 30 dias.
- A conta desativada nao pode autenticar.

Estado: Implementado.

### REQ-AUTH-003 - Renovacao de sessao

O sistema deve renovar uma sessao por meio de um refresh token valido e ativo.

Regras:

- Um refresh token usado deve ser revogado.
- A nova sessao deve permanecer na mesma familia de tokens.
- O mesmo refresh token nao pode ser usado duas vezes com sucesso.
- A reutilizacao detectada revoga toda a familia.

Estado: Implementado.

### REQ-AUTH-004 - Logout

O sistema deve revogar o refresh token fornecido pelo usuario.

Estado: Implementado.

### REQ-AUTH-005 - Autorizacao por papeis

O sistema deve proteger rotas por autenticacao e papeis.

Regras:

- Rotas diferentes de autenticaçao exigem autenticacao.
- `/api/v1/admin/**` exige `ADMIN`.
- `/api/v1/manager/**` permite `ADMIN` ou `MANAGER`.
- Cadastro publico nao pode atribuir `ADMIN` ou `MANAGER`.

Estado: Implementado.

## Requisitos planejados

| ID | Requisito | Prioridade |
| --- | --- | --- |
| REQ-TENANT-001 | Vincular usuarios e recursos a tenants | P0 |
| REQ-MEETING-001 | Criar reunioes e participantes | P0 |
| REQ-MEETING-002 | Receber transcricoes por upload seguro | P0 |
| REQ-MINUTES-001 | Processar transcricoes por IA de forma assincrona | P0 |
| REQ-MINUTES-002 | Validar e rastrear evidencias das informacoes geradas | P0 |
| REQ-MINUTES-003 | Permitir revisao humana e versionamento | P0 |
| REQ-MINUTES-004 | Aprovar e exportar atas | P1 |
| REQ-AUDIT-001 | Registrar eventos sensiveis e operacionais | P1 |
| REQ-DASH-001 | Exibir indicadores por tenant | P1 |
| REQ-SEARCH-001 | Pesquisar atas e evidencias dentro do tenant | P2 |
