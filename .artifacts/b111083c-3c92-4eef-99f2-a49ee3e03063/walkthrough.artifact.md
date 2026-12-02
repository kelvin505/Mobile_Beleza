# Walkthrough - Restrict Scheduling & Calendar View on Past Dates and Times

Successfully updated the application logic and calendar UI view to prevent users from seeing, navigating to, or scheduling appointments on past dates and times.

## Changes

### Agendamento Component

#### [AgendamentoActivity.java](file:///C:/Users/ana60103956/StudioProjects/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Agendamento/AgendamentoActivity.java)

- **Calendar Minimum Date (`configurarCalendario`)**: Configured `MaterialCalendarView` state with `setMinimumDate(CalendarDay.from(Calendar.getInstance()))` so users cannot scroll back or view past months and past dates in the calendar picker.
- **Available Dates Filter (`carregarDiasDisponiveis`)**: Added SQL condition `d.data_disponibilidade >= CURDATE()` and Java calendar check to ensure past dates are excluded.
- **Available Time Slots Filter (`carregarHorariosDisponiveis`)**: If the selected date is today (`CURDATE()`), filtered out time slots whose start time has already passed.
- **Confirmation Validation (`confirmarAgendamento`)**: Added pre-booking validation parsing the chosen date and time and verifying that it is strictly in the future (`after(new Date())`).

## Verification Results

### Automated Tests
- Successfully built project with `app:assembleDebug` without compilation errors.
