# Plano de Implementação - Refatoração do Nome do Pacote

Este plano descreve as etapas para renomear o pacote base do projeto de `com.example.petshop` para `com.senacdf.belezamobile`. Esta é uma mudança abrangente que afeta a estrutura de diretórios, declarações de pacotes, imports e arquivos de configuração.

## Mudanças Propostas

### 1. Configuração do Gradle
#### [MODIFY] [build.gradle.kts](file:///C:/Users/kelvin51837106/Music/Mobili_Beleza/app/build.gradle.kts)
- Alterar `namespace` para `"com.senacdf.belezamobile"`.
- Alterar `applicationId` para `"com.senacdf.belezamobile"`.

### 2. Refatoração de Código Fonte (Java)
Vou atualizar todos os arquivos `.java` nas pastas `src/main/java`, `src/androidTest/java` e `src/test/java`.
- Alterar a declaração de `package` no topo dos arquivos.
- Atualizar todos os `import` que referenciam o pacote antigo.
- Mover fisicamente os arquivos para a nova estrutura de pastas: `com/senacdf/belezamobile/`.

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
