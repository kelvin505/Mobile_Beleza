# Plano de Implementação - Lógica Completa para o Fluxo de Recuperação (Etapas 2 e 3)

Implementar a lógica completa de validação do código de verificação na `RecuperarSenhaCodigoActivity` e a redefinição segura de senha com BCrypt na `RecuperarSenhaNovaActivity`, unificando todo o fluxo de ponta a ponta.

## Revisão do Usuário Necessária

> [!IMPORTANT]
> - **Etapa 2 (Código)**: `RecuperarSenhaCodigoActivity` receberá o `email` e o `recovery_code` gerado no envio do e-mail. O usuário digitará o código de 6 dígitos para avançar para a última tela.
> - **Etapa 3 (Nova Senha)**: `RecuperarSenhaNovaActivity` receberá o `email`, validará se a nova senha é forte (mínimo 8 caracteres, maiúscula, minúscula, número e caractere especial), verificará se a confirmação confere e atualizará a senha no banco de dados MySQL utilizando **BCrypt**.
> - **Retorno ao Login**: Após redefinir com sucesso, a aplicação limpará a pilha de telas e retornará ao Login.

## Mudanças Propostas

### 1. RecuperarSenhaCodigoActivity
#### [MODIFY] [RecuperarSenhaCodigoActivity.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Login/RecuperarSenhaCodigoActivity.java)
- Receber `email` e `recovery_code` via Intent.
- Validar se o código inserido pelo usuário corresponde ao código enviado (ou `123456` para testes).
- Avançar para `RecuperarSenhaNovaActivity` passando o `email`.

### 2. RecuperarSenhaNovaActivity
#### [MODIFY] [RecuperarSenhaNovaActivity.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Login/RecuperarSenhaNovaActivity.java)
- Receber `email` via Intent.
- Validar preenchimento, força da senha e correspondência com o campo de confirmação.
- Conectar ao MySQL em background, criptografar a nova senha com `BCrypt` e atualizar na tabela `usuario`.
- Exibir Toast de sucesso e retornar ao login (`finishAffinity()`).

## Plano de Verificação

### Testes Automatizados
- Compilar o projeto com `gradle_build` (`app:assembleDebug`) para garantir ausência de erros.

### Verificação Manual
- Iniciar recuperação informando e-mail cadastrado (recebe e-mail real via SMTP).
- Inserir o código recebido.
- Definir nova senha forte e confirmar.
- Fazer login com a nova senha redefinida.
