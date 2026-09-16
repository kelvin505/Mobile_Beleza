# Resumo das Alterações - Salvar Unidade Independentemente

Agora é possível salvar ou atualizar as informações de uma unidade (nome, endereço e status) sem a necessidade de criar um novo serviço ao mesmo tempo.

## O que foi alterado

### Interface do Usuário
- **Botão de Ação:** Adicionado o botão **"Salvar Apenas Unidade"** em [activity_manage_services.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/layout/activity_manage_services.xml). Ele foi estilizado como um botão de contorno (`OutlinedButton`) para se diferenciar da ação principal de salvar serviço.
- **Strings:** Adicionada a string `btn_save_unit_only` em [strings.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/values/strings.xml).

### Lógica de Negócio
- **Novo Método:** Implementado o método `salvarApenasUnidade()` em [ManageServicesActivity.java](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Admin/ManageServicesActivity.java).
- **Fluxo de Trabalho:**
    - O usuário pode selecionar uma unidade existente, alterar seu endereço ou status e clicar em "Salvar Apenas Unidade".
    - O sistema atualiza o banco de dados e **recarrega automaticamente a lista de unidades** na tela, permitindo que as mudanças sejam vistas imediatamente sem precisar sair da tela.
    - Também funciona para cadastrar uma nova unidade isoladamente.

## Como verificar

1.  Abra a tela de **Gerenciar Serviços**.
2.  Selecione uma unidade que já existe.
3.  Mude o endereço ou o status (ex: para "Desativado").
4.  Clique no botão **"Salvar Apenas Unidade"**.
5.  Observe a mensagem de sucesso e note que a lista de unidades foi atualizada com as novas informações, permanecendo na mesma tela.
