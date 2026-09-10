# Plano de Refatoração: De "Pet" para "Beleza"

Este plano descreve a renomeação sistemática de arquivos, classes e identificadores (IDs) que ainda utilizam o termo "Pet", substituindo-os por termos adequados ao sistema de Salão de Beleza (Beleza DB).

## User Review Required

> [!WARNING]
> **Renomeação de Arquivos:** Esta operação alterará nomes de arquivos físicos e pacotes no Java. Embora a lógica de negócio permaneça a mesma, as referências internas (imports e vínculos de layout) serão atualizadas para garantir que o projeto continue compilando.

---

## Mudanças Propostas

### 1. Renomeação de Arquivos e Pacotes

- **Pacote Java:** `com.example.petshop.ui.PetsList` $\rightarrow$ `com.example.petshop.ui.Services`
- **Fragmento:** `PetsListFragment.java` $\rightarrow$ `ServicesFragment.java`
- **Layouts XML:**
    - `fragment_pets_list.xml` $\rightarrow$ `fragment_services.xml`
    - `item_pet.xml` $\rightarrow$ `item_service.xml`
- **Imagens:** `ic_pets.xml` $\rightarrow$ `ic_beauty_generic.xml` (ou remoção se não houver uso).

### 2. Atualização de Identificadores (IDs) e Referências

Para manter a consistência entre o XML e o código Java, os IDs de visualização serão atualizados:

- `rvPets` $\rightarrow$ `rvServices`
- `tvNoPets` $\rightarrow$ `tvNoServices`
- `fabAddPet` $\rightarrow$ `fabAddService`
- `spPets` $\rightarrow$ `spServices` (utilizado no agendamento para escolher o procedimento).
- `tvPetName` $\rightarrow$ `tvServiceName`
- `tvPetInfo` $\rightarrow$ `tvServiceInfo`
- `ivPetIcon` $\rightarrow$ `ivServiceIcon`

### 3. Strings e Branding (Recursos)

No arquivo `strings.xml`, as chaves que ainda referenciam pets serão renomeadas:

- `menu_pets` $\rightarrow$ `menu_services`
- `title_my_pets_section` $\rightarrow$ `title_services_section`
- `pet_name_1, 2, 3...` $\rightarrow$ `service_name_1, 2, 3...`

### 4. Configuração de Navegação

- Atualizar o arquivo `mobile_navigation.xml` para refletir o novo nome do fragmento e layout da lista de serviços.
- Atualizar `MainActivity.java` para sincronizar os IDs do Menu com os novos IDs de navegação.

## Plano de Verificação

### Verificação Técnica
- Garantir que o projeto compila sem erros de "Símbolo não encontrado".
- Validar se o ViewBinding gera as classes corretas (`FragmentServicesBinding` em vez de `FragmentPetsListBinding`).

### Verificação Visual
- Abrir a aba de "Serviços" e validar se a lista carrega corretamente.
- Verificar se a navegação entre Início e Serviços continua funcionando.
