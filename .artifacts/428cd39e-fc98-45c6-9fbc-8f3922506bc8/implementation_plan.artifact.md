# Plano de Implementação - Padronização de Botões (Laranja Senac)

Este plano visa padronizar todos os botões do aplicativo "Mobili Beleza" utilizando a cor laranja característica do Senac (`#F7941E`), garantindo consistência visual em todo o app.

## User Review Required

> [!IMPORTANT]
> A padronização será aplicada via Tema (Styles), o que afetará a maioria dos botões automaticamente. Botões com cores específicas (como "Cancelar" em vermelho) serão preservados ou ajustados conforme a necessidade semântica.

## Mudanças Propostas

### Design System / Estética
- A cor principal dos botões será `@color/senac_laranja`.
- O texto nos botões laranja será `@color/black` (conforme definido em `colorOnSecondary`).
- Botões de contorno (Outlined) e botões de texto (TextButton) também seguirão a paleta laranja para estados de foco e texto.

---

### [Componente: Recursos de Estilo]

#### [MODIFY] [themes.xml](file:///C:/Users/Leandro53510906/AndroidStudioProjects/Mobili_Beleza/app/src/main/res/values/themes.xml)
- Criar e definir `Widget.Senac.Button` herdando de `Widget.MaterialComponents.Button`.
- Definir `materialButtonStyle` no tema principal para usar o novo estilo.
- Criar variações para `OutlinedButton` e `TextButton` se necessário para manter a coerência.

---

### [Componente: Layouts]

#### [MODIFY] [Layout Files](file:///C:/Users/Leandro53510906/AndroidStudioProjects/Mobili_Beleza/app/src/main/res/layout/)
- Remover `android:backgroundTint` fixos que agora serão providos pelo tema.
- Garantir que botões de ação primária não tenham cores conflitantes.
- Arquivos afetados:
    - `activity_login.xml`
    - `activity_agendamento_detail.xml`
    - `activity_admin.xml`
    - `activity_cadastro.xml`
    - `fragment_perfil.xml`
    - E outros identificados na pesquisa.

## Plano de Verificação

### Verificação Manual
- Abrir as telas de Login, Cadastro, Perfil e Agendamento no Android Studio Preview ou emulador para validar a cor laranja.
- Confirmar se o contraste entre o fundo laranja e o texto preto está adequado e legível.
- Verificar se botões "especiais" (como o de Logar ou Salvar) estão destacados corretamente.
