# Arquitetura Android

## Decisao

Receita na Medida sera Android-only no MVP, sem KMP.

A arquitetura segue o VaiVolta: modulo unico `:app`, packages por camada e feature, Compose na UI, Hilt para injecao, Room para banco local e DataStore para preferencias.

## Modulo

```text
:app
```

Evitar modularizacao prematura. A separacao inicial sera por packages, contratos e testes. Novos modulos so entram quando houver motivo concreto.

## Package base proposto

```text
br.com.receitanamedida
```

## Estrutura proposta

```text
br.com.receitanamedida
├── core
│   ├── data
│   │   └── mapper
│   ├── database
│   │   ├── dao
│   │   ├── entity
│   │   └── projection
│   ├── datastore
│   ├── designsystem
│   │   ├── component
│   │   ├── icon
│   │   ├── preview
│   │   └── theme
│   ├── di
│   └── domain
│       ├── model
│       ├── repository
│       └── usecase
├── feature
│   ├── conversion
│   │   └── component
│   ├── ingredientlist
│   │   └── component
│   ├── settings
│   └── history
└── navigation
```

## Camadas

### Domain

Models, regras puras, use cases e interfaces de repository.

Nao conhece Compose, Room, DataStore, Hilt, `Context` ou recursos Android.

### Data

Implementa repositories e mappers. Pode conhecer database, datastore e servicos Android.

### Database

Room, DAOs, entities, projections, migrations e seeds.

### Datastore

Preferencias locais atras de interface.

### Design system

Componentes Compose compartilhados. Componentes de design system sao stateless e recebem estado/lambdas.

### Feature

Screens, ViewModels, UiState e componentes locais.

## Padrao de fluxo de dados

1. UI envia acao para ViewModel.
2. ViewModel atualiza estado local ou chama repository/use case.
3. Use case aplica regra de dominio.
4. Repository acessa banco, preferencias ou servico.
5. Resultado volta como estado imutavel.
6. Screen compoe a UI com base no estado.

## Contratos principais

- `IngredientListParser`: extrai medidas e preserva o texto.
- `ConversionEngine`: dominio puro que aplica catalog/MVP-INGREDIENTS.md e docs/domain/conversion-engine.md.
- `MvpIngredientCatalog`: seed estatico inicial para testes; depois sera substituido por repositório carregando o asset versionado.
- `ConvertIngredientListUseCase`: orquestra conversoes por item e pendencias sem bloquear a lista.
- `IngredientRepository`.
- `ConversionHistoryRepository`.
- `PreferencesRepository`.
- `DraftRepository`: salva e recupera ingredientes e ajustes locais.

Calculo do fator e escolha da unidade de exibicao pertencem ao dominio/apresentacao testavel, nunca a Screen. Rendimento pode representar porcoes ou unidades produzidas.
Navegacao conceitual vigente: references/plano_conceitual_telas_conversor_culinario_v3.html. Revisao de item e estado contextual, sem conferencia obrigatoria de toda a lista. Forma e opcional e sua etapa de entrega ainda nao foi definida.

## Regra herdada do VaiVolta

Screen compoe. Ela nao implementa.

No Receita na Medida, uma Screen nao deve:

- calcular conversao;
- decidir quando solicitar densidade;
- inferir ingrediente;
- formatar numero complexo;
- acessar repository;
- conhecer entidade de banco.
