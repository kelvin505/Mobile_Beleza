# Remover Completamente o Modo Noturno

Remove all dark/night mode support from the application, forcing the light theme across the app, removing the night theme resources, and removing the dark mode switch from the profile screen.

## User Review Required

> [!IMPORTANT]
> This will permanently remove the dark mode toggle from the Profile screen and disable system dark mode adherence, ensuring the app always displays in Light Mode.

## Proposed Changes

### Themes and Resources

#### [MODIFY] [themes.xml](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/res/values/themes.xml)
- Change parent themes from `Theme.MaterialComponents.DayNight.*` to `Theme.MaterialComponents.Light.*`.

#### [DELETE] [themes.xml (night)](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/res/values-night/themes.xml)
- Delete the `values-night/themes.xml` file.

#### [MODIFY] [strings.xml](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/res/values/strings.xml)
- Remove `label_dark_mode` string resource.

### UI & Logic

#### [MODIFY] [fragment_perfil.xml](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/res/layout/fragment_perfil.xml)
- Remove `switchDarkMode` SwitchMaterial and its separator View.

#### [MODIFY] [PerfilFragment.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Perfil/PerfilFragment.java)
- Remove dark mode preference loading, `switchDarkMode` checked change listener, and `AppCompatDelegate.setDefaultNightMode` calls.

## Verification Plan

### Automated Tests
- Run Gradle build (`gradle_build("app:assembleDebug")`) to ensure all layout references, theme styles, and Java code compile successfully without errors.

### Manual Verification
- Verify that the app builds and runs without dark mode options and always uses the light theme.
