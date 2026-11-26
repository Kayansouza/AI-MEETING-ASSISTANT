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
7. Tamanho/formato do codigo, limite de tentativas, limite de reenvios, invalidacao de codigos anteriores, armazenamento seguro e tratamento de contas/sessoes existentes ainda precisam de decisao.
8. A senha deve conter no minimo 8 pontos de codigo Unicode, incluindo ao menos uma letra maiuscula, uma minuscula, um digito e um caractere especial nao branco.
9. Senhas acima de 72 bytes em UTF-8 sao rejeitadas no cadastro; no login, valores acima do limite recebem erro generico de credenciais invalidas antes da verificacao BCrypt. Nenhuma senha e truncada.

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

## Processamento

1. Solicitar processamento deve gerar identificador unico.
2. Requisicoes repetidas devem usar idempotencia.
3. Falhas temporarias devem ser tratadas com retry limitado.
4. Falhas permanentes devem seguir para dead-letter ou revisao manual.
5. Nenhuma operacao de processamento pode perder os estados entre os componentes.
