# Referencia VaiVolta

Projeto analisado: `/Users/letras/AndroidStudioProjects/VaiVolta/`.

## Estrutura observada

VaiVolta usa modulo unico `:app`, com packages internos:

```text
br.com.vaivolta
├── core
│   ├── data
│   ├── database
│   ├── datastore
│   ├── designsystem
│   ├── di
│   └── domain
├── feature
│   ├── home
│   ├── customers
│   ├── history
│   ├── movement
│   ├── more
│   ├── onboarding
│   └── premium
└── navigation
```

## Bibliotecas observadas

- Android Gradle Plugin 8.13.0.
- Kotlin 2.2.20.
- Compose BOM.
- Material 3.
- Navigation Compose.
- Hilt.
- Room com KSP e schema exportado.
- DataStore Preferences.
- Coroutines e Flow.
- JUnit, Truth, Turbine, Robolectric e AndroidX Test.

## Padroes que vamos reaproveitar

- Docs vivas em `docs/`.
- Decisoes registradas com contexto e motivo.
- Specs como contrato de comportamento.
- `Screen` compoe; nao calcula, nao formata, nao implementa regra.
- Componentes compartilhados no design system; componentes locais perto da feature.
- Componentes de design system stateless.
- UI state imutavel por feature.
- ViewModel combina flows e expoe `StateFlow`.
- Repository interface em `core/domain/repository`.
- Implementacao em `core/data`.
- Room atras de DAOs e mappers.
- DataStore atras de interface de preferencias.
- Operacoes criticas em transacao.
- Falhas tratadas com estado e resource id, nao excecao vazando para UI.
- Texto visivel em resources.

## Aplicacao no Receita na Medida

Receita na Medida seguira Android puro no MVP, em modulo unico `:app`, como o VaiVolta.

Estrutura proposta:

```text
br.com.receitanamedida
├── core
│   ├── data
│   ├── database
│   ├── datastore
│   ├── designsystem
│   ├── di
│   └── domain
├── feature
│   ├── conversion
│   ├── ingredientlist
│   ├── settings
│   └── history
└── navigation
```

O dominio continua isolado e testavel, mas dentro do modulo Android.

## Pontos ainda abertos

- Confirmar se o design system sera copiado como base ou recriado com tokens do novo app.
- Confirmar package final: proposta `br.com.receitanamedida`.
