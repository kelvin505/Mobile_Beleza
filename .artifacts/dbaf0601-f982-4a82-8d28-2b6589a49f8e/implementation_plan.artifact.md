# Plano de Implementação - Passagem de Unidade e Procedimento para o Agendamento

Corrigir o fluxo de agendamento na tela principal (`DashboardFragment`) para que, ao clicar em um serviço, a tela de agendamento (`AgendamentoActivity`) abra com a unidade selecionada e o procedimento escolhidos pré-carregados (em vez de carregar sempre "Ceilândia e Alongamento de Unhas"). Além disso, exibir a unidade junto às informações do serviço na tela principal.

## Revisão do Usuário Necessária

> [!IMPORTANT]
> - **Seleção de Unidade e Serviço**: Ao clicar em um serviço na tela principal (`Dashboard`), passaremos a unidade atualmente selecionada no menu superior e o ID/nome do serviço clicado via Intent para `AgendamentoActivity`.
> - **Pré-seleção em `AgendamentoActivity`**: A activity de agendamento irá selecionar automaticamente a unidade correspondente e o procedimento correspondente nos Spinners.
> - **Exibição na Tela Principal**: O card de serviço na tela principal exibirá a unidade atual junto com a descrição do serviço.

## Mudanças Propostas

### Tela Principal / Dashboard

#### [MODIFY] [DashboardFragment.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Dashboard/DashboardFragment.java)
- No clique do item de serviço (`ServiceAdapter`), passar extras no `Intent`:
  - `selected_unit_name`: Nome da unidade atualmente selecionada (`selectedUnitName`).
  - `selected_product_id`: ID do produto/serviço clicado (`item.id`).
  - `selected_product_name`: Nome do produto/serviço (`item.nome`).
- No preenchimento do card de serviço (`onBindViewHolder`), incluir a unidade selecionada (`selectedUnitName`) no campo de informações (`tvServiceInfo`).

### Tela de Agendamento

#### [MODIFY] [AgendamentoActivity.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Agendamento/AgendamentoActivity.java)
- Ler os extras do Intent recebido (`selected_unit_name`, `selected_product_id`, `selected_product_name`).
- Após carregar a lista de unidades no Spinner `spUnidade`, procurar e selecionar a unidade correspondente ao `selected_unit_name`.
- Após carregar os serviços daquela unidade no Spinner `spProcedimento`, procurar e selecionar o serviço correspondente ao `selected_product_id` (ou `selected_product_name`).

## Plano de Verificação

### Testes Automatizados
- Compilar o projeto usando `gradle_build` (`app:assembleDebug`) para garantir que não há erros de compilação.

### Verificação Manual
- Na tela principal (Dashboard), selecionar uma unidade (ex: Taguatinga), clicar em um serviço (ex: Corte Masculino), e verificar se `AgendamentoActivity` abre com a unidade "Taguatinga" e o procedimento "Corte Masculino" já selecionados nos Spinners.
