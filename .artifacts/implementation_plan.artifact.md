# Plano de Implementação - Ajustes de Cabeçalho Full-Width e Paginação de Serviços

Este plano visa corrigir o preenchimento lateral do cabeçalho premium e adicionar controles de paginação (blocos de 10) com setas para a seção de serviços disponíveis na Dashboard.

## Alterações Propostas

### 1. Ajuste do Cabeçalho para Ocupar as Laterais (Full-Width)
Remover as margens horizontais fixas do `FragmentContainerView` principal nos arquivos de configuração do layout base (`content_main.xml`). Isso permitirá que fragmentos tenham seções 100% expandidas de ponta a ponta (como o banner escuro do Senac), enquanto os conteúdos internos mantêm seu próprio espaçamento seguro (`padding` / `margin`).

#### [MODIFY] [content_main.xml](file:///C:/Users/Leandro53510906/AndroidStudioProjects/Mobili_Beleza/app/src/main/res/layout/content_main.xml)
#### [MODIFY] [content_main.xml (w600dp)](file:///C:/Users/Leandro53510906/AndroidStudioProjects/Mobili_Beleza/app/src/main/res/layout-w600dp/content_main.xml)
#### [MODIFY] [content_main.xml (w1240dp)](file:///C:/Users/Leandro53510906/AndroidStudioProjects/Mobili_Beleza/app/src/main/res/layout-w1240dp/content_main.xml)
- Remover `android:layout_marginLeft="@dimen/fragment_horizontal_margin"` e `android:layout_marginRight="@dimen/fragment_horizontal_margin"`.

### 2. Criação dos Vetores de Setas de Navegação
Adicionar chevrons/setas para navegação de paginação no diretório de recursos de drawable.

#### [NEW] [ic_arrow_left.xml](file:///C:/Users/Leandro53510906/AndroidStudioProjects/Mobili_Beleza/app/src/main/res/drawable/ic_arrow_left.xml)
#### [NEW] [ic_arrow_right.xml](file:///C:/Users/Leandro53510906/AndroidStudioProjects/Mobili_Beleza/app/src/main/res/drawable/ic_arrow_right.xml)

### 3. Atualização do Layout da Dashboard
Adicionar os botões de seta ao lado do título da seção "Serviços Disponíveis".

#### [MODIFY] [fragment_dashboard.xml](file:///C:/Users/Leandro53510906/AndroidStudioProjects/Mobili_Beleza/app/src/main/res/layout/fragment_dashboard.xml)
- Alterar o `llServicesTitle` para incluir os botões `btnPrevServices` e `btnNextServices`.

### 4. Implementação da Lógica de Paginação em Blocos de 10
Atualizar o fragmento Java da Dashboard para controlar o índice da página atual e fazer consultas paginadas via SQL (`LIMIT 10 OFFSET ?`).

#### [MODIFY] [DashboardFragment.java](file:///C:/Users/Leandro53510906/AndroidStudioProjects/Mobili_Beleza/app/src/main/java/com/example/petshop/ui/Dashboard/DashboardFragment.java)
- Adicionar variável de controle `currentServicePage`.
- Configurar cliques em `btnPrevServices` e `btnNextServices`.
- Atualizar `carregarServicos()` para consultar com paginação e habilitar/desabilitar os botões de acordo com a quantidade de itens retornados.

## Plano de Verificação

### Testes Automatizados
- Executar build do projeto via Gradle para garantir integridade e ausência de erros de compilação.
  `./gradlew :app:compileDebugJavaWithJavac`

### Verificação Manual
- Validar no emulador se o cabeçalho preto preenche completamente as laterais da tela (sem bordas brancas).
- Verificar se a paginação de serviços avança e retrocede em blocos de até 10 itens de forma consistente.
