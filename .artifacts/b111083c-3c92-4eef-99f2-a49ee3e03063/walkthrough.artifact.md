# Walkthrough - Restrict Procedures and Calendar on Past Dates

Successfully updated the application logic so that procedures (products) without any available dates for today or subsequent days are filtered out from the procedure selection dropdown.

## Changes

### Agendamento Component

#### [AgendamentoActivity.java](file:///C:/Users/ana60103956/StudioProjects/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Agendamento/AgendamentoActivity.java)

- **Procedures Filter (`carregarServicosPorUnidade`)**: Updated the SQL query to join with `disponibilidade d` and require `d.data_disponibilidade >= CURDATE()`. Now, procedures that do not have any available dates for the current day or future days will no longer appear in the procedure list.
- **Calendar Minimum Date (`configurarCalendario`)**: Configured `MaterialCalendarView` state with `setMinimumDate(CalendarDay.from(Calendar.getInstance()))`.
- **Available Dates Filter (`carregarDiasDisponiveis`)**: Restricted to `d.data_disponibilidade >= CURDATE()`.
- **Available Time Slots Filter (`carregarHorariosDisponiveis`)**: Filtered out past time slots on current date.
- **Confirmation Validation (`confirmarAgendamento`)**: Verified that selected date/time is strictly in the future.

## Verification Results

### Automated Tests
- Successfully built project with `app:assembleDebug` without compilation errors.
