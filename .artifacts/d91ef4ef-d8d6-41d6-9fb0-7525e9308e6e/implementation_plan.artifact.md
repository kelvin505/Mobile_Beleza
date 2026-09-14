# Plano de Implementação - Alinhamento Visual Web e Android

Este plano visa unificar a identidade visual do aplicativo Android com o modelo web recém-desenvolvido, adotando a estética "Premium" do Senac (Preto, Laranja e Branco).

## User Review Required

> [!IMPORTANT]
> A mudança de cor principal de Azul para Preto/Laranja é uma alteração significativa na identidade visual da marca no aplicativo.

## Propostas de Mudanças

### Identidade Visual (Cores e Temas)

#### [MODIFY] [colors.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/values/colors.xml)
*   Substituir tons de azul pelos tons oficiais da web:
    *   `senac_laranja`: #F7941E
    *   `fundo_dark`: #000000
    *   `fundo_footer`: #0F172A
    *   `texto_escuro`: #1E293B
    *   `texto_mutado`: #64748B
    *   `borda_suave`: #E2E8F0
    *   `sucesso`: #10B981

#### [MODIFY] [themes.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/values/themes.xml)
*   Atualizar `colorPrimary` para `fundo_dark`.
*   Atualizar `colorSecondary` para `senac_laranja`.
*   Ajustar `statusBarColor` e outras variantes para refletir o novo esquema.

### Layout do Dashboard (Home)

#### [MODIFY] [fragment_dashboard.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/layout/fragment_dashboard.xml)
*   **Header:** Mudar de azul para `fundo_dark` com uma borda inferior laranja.
*   **Seções:** Implementar o estilo de título com borda lateral laranja (`titulo-secao` na web).
*   **Cards:** Atualizar o estilo dos cards para usar `fundo_card` (#F8FAFC) e cantos arredondados de 12dp, com elevação suave.
*   **Hero/Banner:** Adaptar o banner inicial para se assemelhar ao carrossel da web.

### Navegação e Componentes

#### [MODIFY] [app_bar_main.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/layout/app_bar_main.xml)
*   Garantir que a Toolbar utilize o fundo preto com a linha laranja inferior.

#### [MODIFY] [content_main.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/layout/content_main.xml)
*   Ajustar as cores da `BottomNavigationView`.

## Plano de Verificação

### Testes Manuais
*   Verificar a aplicação do novo tema em todas as telas principais.
*   Validar o alinhamento das seções no Dashboard com o modelo visual da Web.
*   Confirmar a legibilidade dos textos com as novas cores de fundo.
