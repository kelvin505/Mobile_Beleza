# Restrict Date and Time Selection Based on System Availability

## Problem Description
Currently, `AgendamentoActivity` allows picking any date via calendar and choosing time slots. The user wants to refine this behavior:
1. **Practice Date (`etDate`):** The date should default to the available date in the system for that service/practice. Changing the date (opening the calendar picker) should **only be allowed if there are multiple (`> 1`) available dates** for that practice in the system.
2. **Time Slot (`spTimes`):** The user should only be able to choose a time if there are **multiple (`> 1`) time slots** available for that service on that specific day. Otherwise, if there is only 1 time slot, it is automatically selected; if 0, none.

## User Review Required
> [!IMPORTANT]
> - Date selection will be restricted: clicking the date field/icon will check if `diasDisponiveis.size() > 1`. If there is only 1 date available, clicking it will show a message indicating there are no other dates available.
> - The initial date will automatically default to the first available date in the system for that service rather than arbitrary `today` (unless `today` is available).
> - Time selection will reflect available slots: if only 1 slot exists, it's auto-selected. If multiple exist, the dropdown is enabled for user choice.

## Proposed Changes

### Agendamento Component

#### [MODIFY] [AgendamentoActivity.java](file:///C:/Users/Leandro53510906/AndroidStudioProjects/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Agendamento/AgendamentoActivity.java)
- Update `carregarDiasDisponiveis()` and product/unit selection flow to:
  1. Load available dates for the selected unit and product.
  2. Set `etDate` to the first available date in the system (or today if valid).
  3. Control click listeners on `etDate` / `tilDate` so that `mostrarCalendarioColorido()` is only invoked if `diasDisponiveis.size() > 1`. If `diasDisponiveis.size() <= 1`, show a Toast (e.g., "Apenas esta data está disponível para este serviço").
- Update `carregarHorariosDisponiveis()` to:
  1. Load available slots into `slotList`.
  2. If `slotList.size() == 1`, pre-select it and optionally disable or restrict spinner interaction if only 1 slot exists (or leave spinner to show the single slot).

## Verification Plan

### Automated Tests
- Build the app using gradle build (`app:assembleDebug`) to verify compilation.

### Manual Verification
- Test scheduling services with single vs multiple available dates/times.
- Verify date picker only opens when multiple dates exist.
