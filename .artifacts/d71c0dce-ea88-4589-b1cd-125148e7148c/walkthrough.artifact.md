# Walkthrough - Automação Direta da Verificação de Disponibilidade via Banco de Dados

Reestruturada a verificação de disponibilidade no **Dashboard** (`DashboardFragment.java`) e na tela de **Serviços** (`ServicesFragment.java`) para consultar de forma direta e automatizada a existência de vagas cadastradas na tabela `disponibilidade` para cada unidade.

## Changes

### Automation & Queries

#### [MODIFY] [DashboardFragment.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Dashboard/DashboardFragment.java)
- A verificação de vagas de cada produto para a unidade selecionada passou a consultar diretamente a tabela `disponibilidade` combinada com o total de agendamentos (`agendamento`).
- Se houver qualquer horário cadastrado na unidade para o produto com vagas remanescentes (`total_vagas - ocupados > 0` ou sem limite estipulado), a flag `disponivel` é marcada como `true` (tag verde "Disponível"). Caso contrário, `false` (tag vermelha "Indisponível").

#### [MODIFY] [ServicesFragment.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Services/ServicesFragment.java)
- Aplicada a mesma consulta direta automatizada na listagem geral de serviços.

## Verification Results

### Automated Tests
- Build do Gradle (`app:assembleDebug`) executado com sucesso: `BUILD SUCCESSFUL`.
