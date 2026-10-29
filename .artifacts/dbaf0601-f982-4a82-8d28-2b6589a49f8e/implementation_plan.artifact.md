# Plano de Implementação - Exibição do Próximo Agendamento na Tela Principal

Atualizar a seção de agendamentos na tela principal (`DashboardFragment`) para exibir apenas o **único próximo agendamento mais próximo** (com data e horário futuros em relação ao momento atual), ocultando agendamentos passados e limitando a exibição a 1 item, além de alterar o título da seção de "Seus Agendamentos" para "Próximo Agendamento".

## Revisão do Usuário Necessária

> [!IMPORTANT]
> - **Título da Seção**: Alterado de "Seus Agendamentos" para "Próximo Agendamento" em `fragment_dashboard.xml`.
> - **Filtro e Limite de Agendamentos**: Atualização da query SQL em `DashboardFragment.java` para utilizar `CONCAT(h.data_disponibilidade, ' ', h.hora_inicio) >= NOW()` e `LIMIT 1`. Dessa forma, apenas o compromisso mais próximo que ainda não ocorreu será exibido, sumindo automaticamente após o vencimento do horário.

## Mudanças Propostas

### 1. Layout XML
#### [MODIFY] [fragment_dashboard.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/layout/fragment_dashboard.xml)
- Alterar o texto do TextView de "Seus Agendamentos" para "Próximo Agendamento".

### 2. Lógica do Dashboard
#### [MODIFY] [DashboardFragment.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Dashboard/DashboardFragment.java)
- Atualizar a consulta SQL em `carregarAgendamentos()` para comparar a data e hora completa (`CONCAT(h.data_disponibilidade, ' ', h.hora_inicio) >= NOW()`) e adicionar `LIMIT 1` para retornar apenas o compromisso mais próximo.

## Plano de Verificação

### Testes Automatizados
- Compilar o projeto com `gradle_build` (`app:assembleDebug`) para garantir ausência de erros de compilação.

### Verificação Manual
- Na tela principal, verificar se o título exibe "Próximo Agendamento" e se apenas o compromisso futuro mais próximo é exibido.
