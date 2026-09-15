# Adicionar Campo de Confirmar Senha na Tela de Cadastro

Este plano descreve a inclusão de um campo "Confirmar Senha" na tela de cadastro, com a respectiva lógica de validação para garantir que as senhas coincidam.

## Mudanças Propostas

### Recursos do Sistema

#### [MODIFY] [strings.xml](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/res/values/strings.xml)
- Adicionar a string `hint_confirm_password` para o novo campo.

### Interface do Usuário (UI)

#### [MODIFY] [activity_cadastro.xml](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/res/layout/activity_cadastro.xml)
- Inserir um novo `TextInputLayout` contendo um `TextInputEditText` para o campo de confirmação de senha, posicionado logo após o campo de senha original.

### Lógica de Negócio

#### [MODIFY] [Cadastro.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/example/petshop/Cadastro/Cadastro.java)
- Atualizar o método `cadastrarUsuario()` para:
    - Capturar o valor do novo campo de confirmação de senha.
    - Incluir o novo campo na verificação de campos vazios.
    - Implementar a lógica de comparação entre a senha e a confirmação.
    - Exibir um aviso (Toast) caso as senhas não coincidam.
- **Importante:** A codificação não conterá comentários, conforme solicitado.

## Plano de Verificação

### Verificação Manual
- Inserir senhas diferentes nos campos "Senha" e "Confirmar Senha" e verificar se o aplicativo exibe a mensagem de erro.
- Inserir senhas iguais e verificar se o cadastro prossegue normalmente.
- Deixar o campo "Confirmar Senha" vazio e verificar se a validação de campos obrigatórios é disparada.
