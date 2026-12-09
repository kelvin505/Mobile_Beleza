# Plano de Implementação - Correção da Ordenação no Primeiro Login / Instalação Limpa

Corrigir o comportamento na primeira instalação/login onde as unidades apareciam na ordem padrão (alfabética) porque a permissão de GPS era solicitada de forma assíncrona após o carregamento inicial da Home, e o cache (`isDataLoaded`) impedia a recarga após a permissão ser concedida.

## Revisão do Usuário Necessária

> [!IMPORTANT]
> - **Recarregamento Automático após Permissão**: O `DashboardFragment` agora detectará quando a permissão de localização for concedida ou em cada `onResume()`, forçando uma nova verificação de GPS e re-ordenando as unidades instantaneamente para exibir a mais próxima logo no primeiro login.

## Mudanças Propostas

### 1. DashboardFragment
#### [MODIFY] [DashboardFragment.java](file:///C:/Users/kelvin51837106/Videos/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Dashboard/DashboardFragment.java)
- Sobrescrever `onRequestPermissionsResult` para forçar o recarregamento dos dados (`carregarDadosDashboard(true)`) assim que o usuário aceitar a permissão de localização.
- No `onResume()`, permitir reavaliação da geolocalização e recarregamento se a permissão estiver ativa, garantindo que o primeiro login já exiba a unidade correta sem precisar reabrir o app.

## Plano de Verificação

### Testes Automatizados
- Compilar o projeto com `gradle_build` (`app:assembleDebug`) para garantir ausência de erros de compilação.

### Verificação Manual
- Instalar/limpar dados do app (simulando primeiro login pós-instalação), aceitar a permissão de localização na Home e verificar se a unidade mais próxima é selecionada imediatamente.
