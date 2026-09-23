# Implementation Plan - Registration Form Validations and Confirm Password Field

Enhance the registration screen (`Cadastro.java` and `activity_cadastro.xml`) with comprehensive field validation, Gmail domain check, phone character limit (11 characters), strong password requirements, and a new "Confirm Password" field.

## User Review Required

> [!IMPORTANT]
> Please review the specific validation rules proposed for the registration screen:
> 1. **All Fields Required**: Name, Email, Phone, Password, and Confirm Password must not be empty.
> 2. **Email Validation**: Must be a valid email ending with `@gmail.com`.
> 3. **Phone Validation**: Must have exactly 11 characters (e.g., DDD + 9 digits) with `android:maxLength="11"`.
> 4. **Strong Password Validation**: Password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character.
> 5. **Password Confirmation**: Password and Confirm Password must match exactly.
> 6. **New UI Field**: Added `tilConfirmPassword` / `etConfirmPassword` in `activity_cadastro.xml`.

## Proposed Changes

### UI / Layout

#### [MODIFY] [activity_cadastro.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/layout/activity_cadastro.xml)
- Add `android:maxLength="11"` and `android:inputType="phone"` to `etPhone`.
- Add a new `com.google.android.material.textfield.TextInputLayout` (`tilConfirmPassword`) and `TextInputEditText` (`etConfirmPassword`) with `android:inputType="textPassword"` and `app:endIconMode="password_toggle"` right after password field.

### Strings

#### [MODIFY] [strings.xml](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/res/values/strings.xml)
- Add string resource `hint_confirm_password` ("Confirmar Senha").

### Logic / Activity

#### [MODIFY] [Cadastro.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Cadastro/Cadastro.java)
- Update `cadastrarUsuario()` to:
  - Check that all fields are filled.
  - Validate email contains/ends with `@gmail.com`.
  - Validate phone length is 11 characters.
  - Validate password strength (min 8 chars, uppercase, lowercase, number, special char).
  - Validate password equals confirmation password.

## Verification Plan

### Automated Tests
- Build project using `gradle_build` to ensure no compilation or resource errors.

### Manual Verification
- Deploy the app and test the registration screen with invalid cases (empty fields, non-gmail email, phone < or > 11 chars, weak password, mismatched passwords) and valid cases.
