# Plano de Implementação - Setas Brancas e Padronização de Cabeçalhos

Este plano visa atualizar os ícones de navegação (setas de voltar) para branco e aplicar a padronização visual "Senac Premium" (barra preta com linha laranja) nas telas solicitadas.

## Propostas de Mudanças

### Padronização de Layouts

As seguintes telas serão atualizadas para usar o ícone `@drawable/ic_back_white` e incluir a linha laranja de destaque abaixo da Toolbar:

#### [MODIFY] [activity_agendamento.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/layout/activity_agendamento.xml)
*   Alterar `app:navigationIcon` para `@drawable/ic_back_white`.
*   Adicionar `<View>` laranja abaixo da Toolbar dentro do `AppBarLayout`.

#### [MODIFY] [activity_admin.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/layout/activity_admin.xml)
*   Alterar `app:navigationIcon` para `@drawable/ic_back_white`.
*   Adicionar `<View>` laranja abaixo da Toolbar.

#### [MODIFY] [activity_manage_users.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/layout/activity_manage_users.xml)
*   Alterar `app:navigationIcon` para `@drawable/ic_back_white`.
*   Adicionar `<View>` laranja abaixo da Toolbar.

#### [MODIFY] [activity_manage_services.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/layout/activity_manage_services.xml)
*   Alterar `app:navigationIcon` para `@drawable/ic_back_white`.
*   Adicionar `<View>` laranja abaixo da Toolbar.

## Plano de Verificação

### Testes Manuais
1.  **Tela de Agendamento:** Abrir a tela de agendamento e verificar se a seta é branca e se há a linha laranja abaixo do título.
2.  **Painel Administrativo:** Acessar o painel admin (após login como instrutor) e validar o visual.
3.  **Gestão de Usuários/Serviços:** Navegar para as telas de gerenciamento e confirmar a padronização.
4.  **Funcionalidade:** Garantir que o clique na seta continua fechando a Activity e retornando para a tela anterior.
