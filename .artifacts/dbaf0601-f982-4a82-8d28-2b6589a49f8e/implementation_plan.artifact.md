# Plano de Implementação - Validações no Formulário de Cadastro e Campo Confirmar Senha

Adicionar validações robustas na tela de cadastro (`Cadastro.java` e `activity_cadastro.xml`), incluindo preenchimento obrigatório de todos os campos, validação de e-mail terminando com `@gmail.com`, limite de 11 caracteres para o telefone, validação de senha forte, adição do campo "Confirmar Senha" e verificação se as senhas coincidem.

## Revisão do Usuário Necessária

> [!IMPORTANT]
> Por favor, revise as regras de validação propostas para a tela de cadastro:
> 1. **Todos os Campos Obrigatórios**: Nome, E-mail, Telefone, Senha e Confirmar Senha devem estar preenchidos.
> 2. **Validação de E-mail**: Deve conter/terminar com `@gmail.com`.
> 3. **Validação de Telefone**: Deve ter exatamente 11 caracteres (ex: DDD + 9 dígitos), com limite de 11 caracteres via `android:maxLength="11"`.
> 4. **Validação de Senha Forte**: A senha deve ter no mínimo 8 caracteres, contendo pelo menos uma letra maiúscula, uma letra minúscula, um número e um caractere especial.
> 5. **Confirmação de Senha**: Os campos Senha e Confirmar Senha devem ser idênticos.
> 6. **Novo Campo na UI**: Adicionado `tilConfirmPassword` e `etConfirmPassword` em `activity_cadastro.xml`.

## Mudanças Propostas

### UI / Layout

#### [MODIFY] [activity_cadastro.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/layout/activity_cadastro.xml)
- Adicionar `android:maxLength="11"` e `android:inputType="phone"` em `etPhone`.
- Adicionar `com.google.android.material.textfield.TextInputLayout` (`tilConfirmPassword`) e `TextInputEditText` (`etConfirmPassword`) com `android:inputType="textPassword"` e `app:endIconMode="password_toggle"` logo abaixo do campo de senha.

### Strings

#### [MODIFY] [strings.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/values/strings.xml)
- Adicionar o recurso de string `hint_confirm_password` ("Confirmar Senha").

### Lógica / Activity

#### [MODIFY] [Cadastro.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Cadastro/Cadastro.java)
- Atualizar `cadastrarUsuario()` para:
  - Verificar se todos os campos estão preenchidos.
  - Validar se o e-mail contém `@gmail.com`.
  - Validar se o telefone possui exatamente 11 caracteres.
  - Validar se a senha é forte (mínimo 8 caracteres, maiúscula, minúscula, número e caractere especial).
  - Validar se a senha e a confirmação de senha conferem.

## Plano de Verificação

### Testes Automatizados
- Compilar o projeto usando `gradle_build` para garantir que não há erros de compilação ou de recursos.

### Verificação Manual
- Executar o aplicativo e testar a tela de cadastro com casos inválidos (campos vazios, e-mail sem @gmail.com, telefone com menos/mais de 11 caracteres, senha fraca, senhas divergentes) e com casos válidos.
