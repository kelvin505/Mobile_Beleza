# Plano de Implementação - Salvar Unidade Independentemente

O objetivo é permitir que o usuário salve as alterações da unidade (endereço, status, nome) sem a necessidade de cadastrar um novo serviço simultaneamente.

## Revisão do Usuário Necessária

> [!NOTE]
> Vou adicionar um novo botão "Salvar Apenas Unidade" na tela de Gerenciar Serviços. Este botão irá atualizar as informações da unidade no banco de dados e recarregar a lista, sem fechar a tela ou exigir campos de serviço.

## Alterações Propostas

### 1. Interface (Layout)

#### [MODIFICAR] [activity_manage_services.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/layout/activity_manage_services.xml)
- Adicionar um novo botão com o ID `btnSaveUnitOnly` acima do botão de salvar serviço.
- O botão terá o texto "Salvar Apenas Alterações da Unidade".

### 2. Lógica de Negócio

#### [MODIFICAR] [ManageServicesActivity.java](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Admin/ManageServicesActivity.java)
- Implementar o método `salvarApenasUnidade()`:
    - Validar se uma unidade foi selecionada ou se o nome da nova unidade foi preenchido.
    - Executar o `INSERT` ou `UPDATE` na tabela `unidade`.
    - Recarregar a lista de unidades chamando `carregarUnidades()` após o sucesso.
- Configurar o listener de clique para o novo botão.

## Plano de Verificação

### Testes Manuais
1. Abrir a tela de "Gerenciar Serviços".
2. Selecionar uma unidade existente.
3. Alterar o status para "DESATIVADO" e o endereço.
4. Clicar no novo botão "Salvar Apenas Alterações da Unidade".
5. Verificar se a lista de unidades é atualizada e os dados persistidos, sem exigir o nome do serviço.
