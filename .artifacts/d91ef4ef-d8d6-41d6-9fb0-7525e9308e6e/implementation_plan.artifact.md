# Plano de Implementação - Atualização e Posicionamento da Logo Senac

Este plano visa atender à solicitação de atualizar a logo do Senac para a versão branca em locais específicos e ajustar seu posicionamento para os cantos da tela em telas de cabeçalho.

## Mudanças Propostas

### 1. Atualização para Logo Branca (`logo_branca_senac`)

A logo branca será aplicada nos seguintes locais:
- **Toolbar Global (`app_bar_main.xml`)**: Utilizada pelas telas de Início (Dashboard), Perfil e Histórico.
- **Dashboard (`fragment_dashboard.xml`)**: Logo no cabeçalho superior.
- **Telas de Agendamento (`activity_agendamento.xml` e `activity_agendamento_detail.xml`)**: Toolbars específicas.
- **Menu Lateral (`nav_header_main.xml`)**: Logo no topo da gaveta de navegação.

### 2. Exceções (Manter Logo Colorida `logosenac`)

Conforme solicitado, a logo permanecerá na versão colorida original nas seguintes telas:
- **Splash Screen (`activity_splash.xml`)**
- **Login (`activity_login.xml`)**
- **Cadastro (`activity_cadastro.xml`)**

### 3. Ajuste de Posicionamento (Mover para o Canto)

Nas telas de Início, Perfil e Agendamentos, a logo será movida mais para o canto da tela:
- **Toolbars (`app_bar_main.xml`, `activity_agendamento.xml`, etc.)**: Alinhamento à direita (`end`) com margem reduzida (8dp).
- **Dashboard (`fragment_dashboard.xml`)**: Redução do preenchimento lateral do cabeçalho para aproximar a logo da borda direita.

## Plano de Verificação

### Verificação Manual
1.  **Splash/Login/Cadastro**: Confirmar que a logo continua colorida e centralizada (ou conforme layout original).
2.  **Dashboard**: Verificar se a logo é branca e está mais próxima do canto superior direito.
3.  **Perfil/Agendamentos**: Verificar na Toolbar se a logo é branca e está alinhada à direita com pouco recuo.
4.  **Menu Lateral**: Confirmar a logo branca no cabeçalho da navegação.
