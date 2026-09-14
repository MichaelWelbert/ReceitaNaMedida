# Arquitetura Android

Status: rebaselined para IA-first.

## Decisao

Receita na Medida continua Android-only no MVP, sem KMP.

A arquitetura segue o VaiVolta: modulo unico `:app`, packages por camada e feature, Compose na UI, Hilt para injecao, DataStore para preferencias/rascunho e Room apenas se necessario para historico/snapshots.

O app nao contem chave de IA, prompt completo de producao ou chamada direta a provedor. Interpretacao culinaria acontece via endpoint controlado.

## Modulo

```text
:app
```

Evitar modularizacao prematura. A separacao inicial sera por packages, contratos e testes.

## Package Base

```text
br.com.receitanamedida
```

## Estrutura Alvo

```text
br.com.receitanamedida
├── core
│   ├── ai
│   │   ├── client
│   │   ├── model
│   │   └── validation
│   ├── data
│   │   └── mapper
│   ├── database
│   ├── datastore
│   ├── designsystem
│   ├── di
│   └── domain
│       ├── model
│       ├── repository
│       └── usecase
├── feature
│   ├── home
│   ├── quickconversion
│   ├── recipeadaptation
│   ├── adaptedrecipe
│   ├── settings
│   └── history
└── navigation
```

## Camadas

### Domain

Models, validadores puros, use cases e interfaces. Nao conhece Compose, Room, DataStore, Hilt, `Context` ou recursos Android.

### AI/Data

Implementa `RecipeAiClient`, cliente fake de fixtures, cliente real de endpoint, mappers e repositories.

### Persistence

DataStore para preferencias e rascunho. Room opcional para historico estruturado. Nao hospedar catalogo local amplo como requisito do MVP IA.

### Feature

Screens, ViewModels, UiState e componentes locais.

## Padrao de Fluxo

1. UI envia acao para ViewModel.
2. ViewModel chama use case.
3. Use case chama `RecipeAiClient` ou aplica ajuste local.
4. Resposta IA passa por `StructuredRecipeValidator`.
5. Resultado validado vira UiState imutavel.
6. Screen compoe a UI com base no estado.

## Contratos Vigentes

- `RecipeAiClient`: envia entrada livre e destino de medidas para backend ou fixture fake.
- `AdaptRecipeUseCase`: orquestra chamada IA, validacao e mapeamento para dominio.
- `QuickConversionUseCase`: usa o mesmo pipeline para um item.
- `StructuredRecipeValidator`: valida schema, sanidade e confidence.
- `RecipeScalingUseCase`: aplica multiplicador/rendimento localmente.
- `PreferencesRepository`.
- `DraftRepository`.
- `ConversionHistoryRepository`.

## Contratos Legados

- `IngredientListParser`.
- `ConversionEngine`.
- `MvpIngredientCatalog`.
- `IngredientRepository`.
- `ConvertIngredientListUseCase`.

Eles podem continuar compilando enquanto a migracao acontece, mas nao devem orientar novas telas ou novos requisitos IA-first.

## Regra Herdada do VaiVolta

Screen compoe. Ela nao implementa.

No Receita na Medida, uma Screen nao deve:

- chamar provedor de IA;
- calcular conversao culinaria;
- validar schema manualmente;
- inferir ingrediente;
- formatar numero complexo;
- acessar repository diretamente;
- conhecer entidade de banco.
