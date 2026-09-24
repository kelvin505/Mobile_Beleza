# Walkthrough - Remoção do Modo Noturno

O modo noturno foi completamente removido do aplicativo, garantindo que o tema claro seja utilizado por padrão e que não haja mais opções de alternância para o modo escuro.

## Alterações Realizadas

### Temas e Recursos
- **[themes.xml](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/res/values/themes.xml)**: Atualizados os temas base da aplicação para herdar de `Theme.MaterialComponents.Light.*` em vez de `DayNight`.
- **Remoção de Arquivo**: Excluído o diretório e arquivo `app/src/main/res/values-night/themes.xml`.
- **[strings.xml](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/res/values/strings.xml)**: Removida a string `label_dark_mode`.

### Interface e Lógica
- **[fragment_perfil.xml](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/res/layout/fragment_perfil.xml)**: Removido o switch `switchDarkMode` e seu separador visual do painel de configurações do perfil.
- **[PerfilFragment.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Perfil/PerfilFragment.java)**: Removido o código de manipulação de preferências e chamadas a `AppCompatDelegate.setDefaultNightMode()`.

## Validação e Testes

### Compilação
- Executado com sucesso o build Gradle (`app:assembleDebug`), confirmando que todos os arquivos compilam corretamente sem erros ou referências órfãs.

> [!NOTE]
> O aplicativo agora opera exclusivamente no tema claro, ignorando configurações de modo escuro do sistema operacional.
