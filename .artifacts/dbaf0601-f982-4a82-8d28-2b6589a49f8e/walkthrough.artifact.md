# Walkthrough - Botão "Reenviar Código" com Cooldown de 3 Minutos

Implementação do botão funcional de reenvio de código na tela de verificação (`RecuperarSenhaCodigoActivity`), acompanhado de um temporizador de contagem regressiva de 3 minutos para evitar envios excessivos.

## Mudanças Realizadas

### 1. Layout e Recursos
- **[activity_recuperar_senha_codigo.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/layout/activity_recuperar_senha_codigo.xml)**:
  - Adicionado o botão `btnResendCode` logo abaixo do botão de verificar código.
- **[strings.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/values/strings.xml)**:
  - Adicionada a string `btn_resend_code` ("Reenviar Código").

### 2. Lógica Backend e Cooldown
- **[RecuperarSenhaCodigoActivity.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Login/RecuperarSenhaCodigoActivity.java)**:
  - Implementado `CountDownTimer` de 3 minutos (180.000 ms) que desabilita o botão e exibe o tempo restante no formato `(MM:SS)`.
  - Configurado o clique do botão `btnResendCode` para gerar um novo token de 6 dígitos no banco MySQL (`passwordresettoken`) e disparar o e-mail real via `EmailSender`.

## Resultados da Verificação

### Testes Automatizados
- O projeto foi compilado com sucesso utilizando `gradle_build` (`app:assembleDebug`), confirmando ausência de erros de compilação.
