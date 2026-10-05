# Walkthrough - Validações na Tela de Cadastro e Campo Confirmar Senha

Implementação de validações e novos campos na tela de cadastro do aplicativo Senac Beleza.

## Mudanças Realizadas

### 1. Layout e Recursos
- **[activity_cadastro.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/layout/activity_cadastro.xml)**:
  - Adicionado `android:maxLength="11"` no campo de telefone (`etPhone`).
  - Adicionado o campo de entrada e layout correspondente para confirmação de senha (`tilConfirmPassword` e `etConfirmPassword`) com alternância de visibilidade de senha (`password_toggle`).
- **[strings.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/values/strings.xml)**:
  - Adicionada a string `hint_confirm_password` ("Confirmar Senha").

### 2. Lógica e Validações
- **[Cadastro.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Cadastro/Cadastro.java)**:
  - Validação de preenchimento obrigatório para todos os campos (Nome, E-mail, Telefone, Senha e Confirmar Senha).
  - Atualizada a validação do e-mail para exigir a presença de `@` e `.` (formato de e-mail padrão).
  - Validação do telefone para garantir exatamente 11 caracteres.
  - Validação de senha forte (`isStrongPassword`: mínimo de 8 caracteres, contendo letra maiúscula, letra minúscula, número e caractere especial).
  - Validação de correspondência entre senha e confirmação de senha.

## Resultados da Verificação

### Testes Automatizados
- O projeto foi compilado com sucesso utilizando `gradle_build` (`app:assembleDebug`), confirmando ausência de erros de sintaxe ou recursos ausentes.
