# Plano de Implementação - Adicionar Unidades e Serviços diretamente no App (Fallback / UI)

O objetivo é disponibilizar as 8 unidades e seus respectivos serviços diretamente na interface do aplicativo (como fallback/dados estáticos no código Java), sem alterar o banco de dados SQL, atendendo à solicitação "mas aqui no site/app, não no banco".

## Unidades e Serviços Mapeados

1. **Ceilândia, Gama, Recanto das Emas, Santa Maria, São Sebastião, Sobradinho, Taguatinga**:
   - design de barba
   - corte masculino
   - depilação
   - design de sobrancelhas
   - extensão de cílios
   - micropigmentação
   - maquiagem
   - drenagem linfática
   - massagem modeladora
   - manicure
   - pedicure
   - alongamento de unhas
   - spa dos pés

2. **Plano Piloto**:
   - corte feminino
   - corte masculino
   - escova
   - chapinha
   - babyliss
   - coloração
   - nutrição capilar
   - reconstrução capilar
   - design de barba

## Alterações Propostas

### [MODIFY] [AgendamentoActivity.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Agendamento/AgendamentoActivity.java)
- Adicionar lista estática de fallback para unidades e serviços caso o banco esteja vazio ou inacessível.

### [MODIFY] [AdminActivity.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/Admin/AdminActivity.java)
- Adicionar lista estática de fallback para unidades e produtos de administração.

### [MODIFY] [ServicesFragment.java](file:///C:/Users/joao57559566/Music/Mobili_Beleza/app/src/main/java/com/senacdf/belezamobile/ui/Services/ServicesFragment.java)
- Adicionar fallback para exibir a lista completa de serviços com suas descrições originais caso o banco esteja vazio.

## Plano de Verificação

### Testes Manuais
- Executar o aplicativo no dispositivo Android e verificar se as unidades aparecem no seletor ("selecionar unidade") e se os serviços e descrições correspondentes são exibidos corretamente na interface.
