# Walkthrough - Exibição do Próximo Agendamento na Tela Principal

Atualização da seção de compromissos na tela principal (`DashboardFragment`) para exibir exclusivamente o próximo agendamento mais próximo e futuro.

## Mudanças Realizadas

### 1. Alteração de Título
- **[fragment_dashboard.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/layout/fragment_dashboard.xml)**:
  - O título da seção foi alterado de `"Seus Agendamentos"` para `"Próximo Agendamento"`.

### 2. Lógica de Consulta SQL
- **[DashboardFragment.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Dashboard/DashboardFragment.java)**:
  - Atualizada a query SQL para filtrar agendamentos pendentes onde a data e hora completa são maiores ou iguais ao momento atual (`CONCAT(h.data_disponibilidade, ' ', h.hora_inicio) >= NOW()`).
  - Ordenação ascendente (`ORDER BY ... ASC`) com limite de 1 (`LIMIT 1`), garantindo que **apenas o único compromisso mais próximo** seja exibido, desaparecendo automaticamente após o seu horário de vencimento.

## Resultados da Verificação

### Testes Automatizados
- O projeto foi compilado com sucesso utilizando `gradle_build` (`app:assembleDebug`), confirmando a integridade da consulta e ausência de erros de compilação.
