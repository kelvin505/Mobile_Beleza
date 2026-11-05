# Integração de Imagens do Cloudinary nos Cards de Serviços

Carregar e exibir as fotos reais dos serviços armazenadas no banco de dados (`imagem_anexo` apontando para URLs do Cloudinary) utilizando Glide nos cards de serviços da aplicação mobile.

## User Review Required

> [!IMPORTANT]
> - Adicionar a dependência do Glide (`com.github.bumptech.glide:glide:4.16.0`) em `app/build.gradle.kts`.
> - Atualizar o adapter de serviços em `ServicesFragment.java` para carregar a URL presente em `s.getImagemAnexo()` usando Glide, com tratamento de fallback/placeholder.

## Proposed Changes

### Dependencies

#### [MODIFY] [build.gradle.kts](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/build.gradle.kts)
- Adicionar biblioteca Glide para carregamento de imagens de URLs (Cloudinary).

### UI & Logic

#### [MODIFY] [ServicesFragment.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Services/ServicesFragment.java)
- Substituir a lógica de ícone estático no `ServicoAdapter` pelo carregamento de imagem via Glide (`Glide.with(context).load(s.getImagemAnexo()).placeholder(...).into(holder.binding.ivServiceIcon)`).

## Verification Plan

### Automated Tests
- Sincronização do Gradle e compilação do projeto (`gradle_build("app:assembleDebug")`).

### Manual Verification
- Executar o app e verificar se os cards de serviços exibem corretamente as fotos vindas do Cloudinary a partir do banco de dados.
