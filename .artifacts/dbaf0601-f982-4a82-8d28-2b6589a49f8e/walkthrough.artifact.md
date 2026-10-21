# Walkthrough - Passagem de Unidade e Procedimento para o Agendamento

Correção do fluxo de agendamento na tela principal para que a unidade e o serviço selecionados sejam passados corretamente para a tela de reserva (`AgendamentoActivity`).

## Mudanças Realizadas

### 1. Tela Principal (Dashboard)
- **[DashboardFragment.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Dashboard/DashboardFragment.java)**:
  - Atualizado o adaptador de serviços (`ServiceAdapter`) para incluir o nome da unidade selecionada (`selectedUnitName`) junto com a descrição no card (`tvServiceInfo`).
  - Ao clicar em um serviço na tela principal, um `Intent` é disparado para abrir `AgendamentoActivity` passando os extras:
    - `selected_unit_name`: Nome da unidade atual.
    - `selected_product_id`: ID do serviço selecionado.
    - `selected_product_name`: Nome do serviço selecionado.

### 2. Tela de Agendamento
- **[AgendamentoActivity.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Agendamento/AgendamentoActivity.java)**:
  - Adicionada a leitura dos extras recebidos via `Intent`.
  - Pré-seleção automática da unidade correspondente no Spinner de unidades (`spUnidade`).
  - Pré-seleção automática do procedimento correspondente no Spinner de procedimentos (`spProcedimento`) após o carregamento dos serviços daquela unidade.

## Resultados da Verificação

### Testes Automatizados
- O projeto foi compilado com sucesso com `gradle_build` (`app:assembleDebug`), confirmando a integridade do código e ausência de erros de compilação.
