# Tasks

- `[x]` Update `AgendamentoActivity.java` to default `etDate` to the first available date from `diasDisponiveis`
- `[x]` Restrict date picker click listener in `AgendamentoActivity.java`
- `[x]` Handle time slot loading and selection behavior
- `[x]` Fix date query parameter type using `ps.setDate()` for MySQL `DATE` columns
- `[x]` Remove duplicate query triggers in `carregarServicosPorUnidade`
- `[x]` Fix ANR (`Input dispatching timed out`) by executing database queries (`carregarDiasDisponiveis` and `carregarHorariosDisponiveis`) asynchronously on background threads and updating UI safely via `runOnUiThread`
- `[x]` Verify build successfully (`app:assembleDebug`)
