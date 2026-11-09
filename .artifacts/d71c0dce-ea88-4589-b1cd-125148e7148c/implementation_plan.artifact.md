# Tag de Disponibilidade nos Cards de Serviços

Adicionar uma tag (badge) no canto superior direito dos cards de serviços informando se o serviço está **Disponível** (verde) ou **Indisponível** (vermelho), com verificação em tempo real no banco de dados sobre vagas de disponibilidade (`disponibilidade`).

## User Review Required

> [!IMPORTANT]
> - A verificação de disponibilidade consultará no banco se o serviço possui vagas restantes (`total_vagas - ocupados > 0`).
> - Se houver pelo menos uma vaga disponível para qualquer dia, o badge será exibido em verde com o texto **"Disponível"**.
> - Se não houver vagas disponíveis, o badge será exibido em vermelho com o texto **"Indisponível"**.

## Proposed Changes

### UI & Layout

#### [MODIFY] [item_service.xml](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/res/layout/item_service.xml)
- Adicionar um `TextView` (`tvAvailabilityBadge`) posicionado no canto superior direito do card usando o fundo `@drawable/bg_status_badge`.
- Ajustar restrições do título (`tvServiceName`) para não se sobrepor ao badge.

### Models & Logic

#### [MODIFY] [Servico.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Services/Servico.java)
- Adicionar o campo `boolean disponivel` e o método `isDisponivel()`.

#### [MODIFY] [ServicesFragment.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Services/ServicesFragment.java)
- Atualizar a consulta SQL para incluir a subconsulta `EXISTS (...) AS disponivel`.
- Atualizar o `ServicoAdapter` para configurar o texto e a cor de fundo do badge (`tvAvailabilityBadge`).

#### [MODIFY] [DashboardFragment.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Dashboard/DashboardFragment.java)
- Atualizar a consulta SQL em `carregarServicos()` para incluir a verificação de disponibilidade (`disponivel`).
- Atualizar a classe estática `DashboardServico` com o campo `boolean disponivel`.
- Atualizar o `ServiceAdapter` para configurar o badge visual (`tvAvailabilityBadge`).

## Verification Plan

### Automated Tests
- Compilar o projeto com Gradle (`gradle_build("app:assembleDebug")`).

### Manual Verification
- Executar a aplicação e verificar os cards na tela principal e na tela de serviços.
- Garantir que os serviços com disponibilidade ativa apresentem o badge verde "Disponível" e serviços sem vagas apresentem o badge vermelho "Indisponível".
