-- Somente PostgreSQL local da maquina do desenvolvedor, usando usuario SQL read-only.
-- Execute em transacao read-only e substitua :test_user_id por parametro UUID
-- configurado no cliente SQL. Nao conecte este arquivo a host remoto ou producao.
BEGIN TRANSACTION READ ONLY;

-- Confirme que as colunas da migracao V2 existem sem ler valores sensiveis.
SELECT table_name, column_name
FROM information_schema.columns
WHERE table_schema = current_schema()
  AND (
      (table_name = 'users' AND column_name IN ('id', 'email_verified', 'email_verified_at', 'created_at'))
      OR (table_name = 'email_verification_challenges'
          AND column_name IN ('user_id', 'status', 'created_at', 'sent_at', 'expires_at',
                              'consumed_at', 'invalidated_at', 'failed_attempts'))
      OR (table_name = 'refresh_sessions'
          AND column_name IN ('id', 'user_id', 'created_at', 'expires_at', 'revoked_at'))
  )
ORDER BY table_name, ordinal_position;

-- Estado da conta; nao consultar email ou credenciais.
SELECT id, email_verified, email_verified_at, created_at
FROM users
WHERE id = CAST(:test_user_id AS UUID);

-- Metadados permitidos do desafio; nunca selecionar code_hash.
SELECT user_id, status, created_at, sent_at, expires_at,
       consumed_at, invalidated_at, failed_attempts
FROM email_verification_challenges
WHERE user_id = CAST(:test_user_id AS UUID)
ORDER BY created_at DESC;

-- Estado de sessao sem selecionar token_hash.
SELECT id, user_id, created_at, expires_at, revoked_at
FROM refresh_sessions
WHERE user_id = CAST(:test_user_id AS UUID)
ORDER BY created_at DESC;

ROLLBACK;
