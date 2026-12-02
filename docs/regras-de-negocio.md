# Regras de Negocio

## Identidade

1. O e-mail e armazenado em forma canonica.
2. O sistema nao informa se um e-mail existe durante falha de login.
3. O cadastro publico cria somente usuarios com papel `USER`.
4. Contas administrativas devem ser provisionadas por processo interno controlado.
5. Senhas sao processadas pelo BCrypt com fator de custo 12.

## Cadastro e verificacao de e-mail

1. O cadastro da automacao aceita exclusivamente enderecos do dominio corporativo exato `telefonica.com`, como `YamiSukehiro@telefonica.com`; outros dominios, aliases e subdominios sao rejeitados.
2. A comparacao do dominio nao diferencia maiusculas de minusculas.
3. A senha deve ter pelo menos 8 caracteres e incluir maiuscula, minuscula, numero e caractere especial.
4. O cadastro inicia com verificacao pendente; somente apos confirmar o codigo o usuario pode acessar a automacao.
5. O codigo enviado ao e-mail expira em 5 minutos.
6. O usuario pode solicitar novo codigo depois de 30 segundos do envio anterior.
7. O codigo e numerico, possui 6 digitos e permite no maximo 5 tentativas por desafio.
8. Sao permitidos no maximo 5 envios por conta em 60 minutos, respeitado o cooldown minimo de 30 segundos.
9. Cada conta possui no maximo um desafio ativo; novo desafio invalida o anterior.
10. Falha de entrega mantem a conta pendente e permite recuperacao por reenvio apos o cooldown; codigo bruto nao e persistido nem registrado.
11. O material de verificacao persistido e HMAC-SHA256 com pepper configuravel.
12. Na migracao, contas preexistentes ficam nao verificadas, refresh sessions sao revogadas e JWTs anteriores sao rejeitados por ausencia de `email_verified=true`.
13. Microsoft Entra ID permanece fora do escopo e sujeito a DEC-017.
14. A senha deve conter no minimo 8 pontos de codigo Unicode, incluindo ao menos uma letra maiuscula, uma minuscula, um digito e um caractere especial nao branco.
15. Senhas acima de 72 bytes em UTF-8 sao rejeitadas no cadastro; no login, valores acima do limite recebem erro generico de credenciais invalidas antes da verificacao BCrypt. Nenhuma senha e truncada.

## JWT e refresh token

1. Access token vale por 15 minutos.
2. Refresh token vale por 30 dias.
3. Refresh token armazenado utiliza hash SHA-256.
4. O refresh token bruto somente existe na resposta ao cliente.
5. Todo refresh gera rotacao para um novo token.
6. Reutilizacao de token revogado invalida a familia inteira.
7. Usuario desativado nao pode continuar o fluxo de sessao.

## Autorizacao

1. Toda rota fora de autenticacao exige token valido.
2. `ADMIN` acessa recursos administrativos.
3. `MANAGER` acessa recursos gerenciais.
4. `USER` possui apenas permissões concedidas por casos de uso.
5. Os cargos Gerente, Gestor, especialista e diretor devem ter acesso total aos recursos e operacoes de negocio dentro da propria equipe/tenant, sem acesso a outros tenants ou a administracao global do sistema.
6. O mapeamento desses cargos para os papeis e permissoes atuais (`ADMIN`, `MANAGER`, `USER`) ainda nao foi definido; nao presumir equivalencia antes da aprovacao do modelo de acesso.

## Tenant

1. Todo recurso de negocio deve pertencer a um tenant.
2. Um cliente nunca pode referenciar recurso de outro tenant.
3. Tenant nunca deve ser determinado somente por cabecalho fornecido pelo cliente.
4. A identidade do tenant deve ser valida antes de consultas, filas, armazenamento ou auditoria.

## IA e atas

1. Texto de transcricao e tratado como dados nao confiaveis.
2. A resposta do modelo deve obedecer a schema valida.
3. Informacoes geradas nao devem ser aprovadas sem revisao humana.
4. Cada informacao deve ser rastreavel a uma evidência de transcricao.
5. Versoes aprovadas nao devem ser sobrescritas.
6. Dados de transcricao nao podem aparecer em logs normais.
7. Prompts, modelo e resultado devem manter proveniencia suficiente.
8. Usuarios com as permissoes gerenciais aprovadas podem escolher destinatarios e distribuir uma ata/minuta repetidamente, sem limite funcional de reenvios.
9. Cada envio de ata/minuta deve gerar um registro rastreavel; o escopo dos destinatarios e o canal de distribuicao ainda precisam ser definidos.

## Processamento

1. Solicitar processamento deve gerar identificador unico.
2. Requisicoes repetidas devem usar idempotencia.
3. Falhas temporarias devem ser tratadas com retry limitado.
4. Falhas permanentes devem seguir para dead-letter ou revisao manual.
5. Nenhuma operacao de processamento pode perder os estados entre os componentes.
