<<<<<<< HEAD
# Plano de Implementação - Refatoração do Nome do Pacote

Este plano descreve as etapas para renomear o pacote base do projeto de `com.example.petshop` para `com.senacdf.belezamobile`. Esta é uma mudança abrangente que afeta a estrutura de diretórios, declarações de pacotes, imports e arquivos de configuração.

## Mudanças Propostas

### 1. Configuração do Gradle
#### [MODIFY] [build.gradle.kts](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/build.gradle.kts)
- Alterar `namespace` para `"com.senacdf.belezamobile"`.
- Alterar `applicationId` para `"com.senacdf.belezamobile"`.
=======
# Plano de Implementação - Setas Brancas e Padronização de Cabeçalhos

Este plano visa atualizar os ícones de navegação (setas de voltar) para branco e aplicar a padronização visual "Senac Premium" (barra preta com linha laranja) nas telas solicitadas.
>>>>>>> 625a9ac769463b62b932289e60751aa6ac9a125e

### 2. Refatoração de Código Fonte (Java)
Vou atualizar todos os arquivos `.java` nas pastas `src/main/java`, `src/androidTest/java` e `src/test/java`.
- Alterar a declaração de `package` no topo dos arquivos.
- Atualizar todos os `import` que referenciam o pacote antigo.
- Mover fisicamente os arquivos para a nova estrutura de pastas: `com/senacdf/belezamobile/`.

<<<<<<< HEAD
### 3. Recursos XML
#### [MODIFY] [mobile_navigation.xml](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/src/main/res/navigation/mobile_navigation.xml)
- Atualizar o atributo `android:name` de todos os destinos (fragmentos) para usar o novo nome do pacote.

### 4. Manifest (se necessário)
Embora o `AndroidManifest.xml` moderno use o `namespace` do Gradle, vou verificar se há referências diretas que precisem de ajuste.

## Plano de Verificação

### Build Automático
- Executar `gradle_sync` para garantir que o IDE reconheça a mudança.
- Tentar um build do projeto para validar que não há erros de compilação ou referências quebradas.

### Verificação Manual
- Validar se o aplicativo abre corretamente no dispositivo após a mudança.
- Confirmar se a navegação entre as telas continua funcionando.

---
> [!IMPORTANT]
> Esta operação moverá muitos arquivos. Recomenda-se ter um backup ou commit atualizado antes de prosseguir.
=======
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
>>>>>>> 625a9ac769463b62b932289e60751aa6ac9a125e
