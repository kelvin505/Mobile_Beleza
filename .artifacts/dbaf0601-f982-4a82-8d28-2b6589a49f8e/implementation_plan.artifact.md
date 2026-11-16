# Plano de Implementação - Botão "Reenviar Código" com Cooldown de 3 Minutos

Adicionar um botão funcional "Reenviar Código" na tela de verificação de código (`RecuperarSenhaCodigoActivity`), equipado com um temporizador (*CountDownTimer*) de 3 minutos (180 segundos) que impede o reenvio excessivo e exibe o tempo restante de espera.

## Revisão do Usuário Necessária

> [!IMPORTANT]
> - **Botão Reenviar Código**: Adicionado em `activity_recuperar_senha_codigo.xml` abaixo do botão de verificar.
> - **Temporizador de 3 Minutos**: Ao entrar na tela ou após solicitar o reenvio, o botão fica desabilitado por 3 minutos, mostrando a contagem regressiva em formato `MM:SS` (ex: `02:59`, `02:58`...).
> - **Geração de Novo Token**: Ao clicar em "Reenviar Código" (quando o tempo esgotar), um novo token de 6 dígitos é gerado, salvo no banco MySQL na tabela `passwordresettoken` e enviado por e-mail através do `EmailSender`.

## Mudanças Propostas

### 1. Layout XML
#### [MODIFY] [activity_recuperar_senha_codigo.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/layout/activity_recuperar_senha_codigo.xml)
- Adicionar `Button` (`btnResendCode`) para reenvio de código logo abaixo de `btnVerifyCode`.

### 2. Recursos de String
#### [MODIFY] [strings.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/values/strings.xml)
- Adicionar strings `btn_resend_code` ("Reenviar Código") e formatações de tempo.

### 3. Activity de Verificação de Código
#### [MODIFY] [RecuperarSenhaCodigoActivity.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Login/RecuperarSenhaCodigoActivity.java)
- Implementar `CountDownTimer` de 3 minutos.
- Configurar clique de `btnResendCode` para gerar novo token, atualizar banco MySQL, enviar e-mail via `EmailSender` em background e reiniciar o temporizador.

## Plano de Verificação

### Testes Automatizados
- Compilar o projeto com `gradle_build` (`app:assembleDebug`) para garantir ausência de erros de compilação.

### Verificação Manual
- Chegar na tela de código de verificação e observar a contagem regressiva de 3 minutos no botão "Reenviar Código".
- Tentar clicar (o botão estará desativado durante o cooldown).
- Aguardar ou testar o reenvio para verificar a chegada de um novo código por e-mail.
