# Motor de Conversao

Status: Superseded para o MVP IA-first.

Este contrato permanece como historico do motor local e pode servir como fallback ou fixture. Ele nao orienta mais o fluxo principal apos a ADR-0031, porque a interpretacao/conversao culinaria principal migrou para endpoint de IA e schema validado.

Status: contrato tecnico inicial para implementacao Android.

## Ordem de decisao

Para o modo gramas e ml, o motor deve avaliar cada linha nesta ordem:

1. Peso explicito no texto, como `(350 g)`.
2. Conversao direta dentro da mesma grandeza, como kg -> g e l -> ml.
3. Unidade pratica preservada, como ovos e pacotes.
4. Equivalencia direta do catalogo MVP.
5. Equivalencia derivada aprovada.
6. Aproximacao de rotulo aprovada.
7. Preservar a linha original com motivo rastreavel.

O erro ou preservacao de uma linha nao bloqueia as outras.

## Estados de resultado

- `Converted`: resultado suportado por conversao direta ou referencia direta.
- `Approximate`: resultado suportado por derivacao/aproximacao aprovada.
- `Preserved`: linha mantida porque a conversao exigiria suposicao fraca.
- `NeedsReview`: reservado para revisao contextual futura.

## Modelos iniciais

- `CulinaryUnit`: unidades que o dominio conhece.
- `FillKind`: enchimento informado pelo usuario.
- `IngredientLineInput`: linha ja parseada.
- `ConversionResult`: resultado independente de UI.
- `IngredientCatalog`: contrato do catalogo local.
- `MvpIngredientCatalog`: implementacao estatica do contrato MVP.

## Seed

O seed tecnico esta em:

- `catalog/seed/mvp_catalog.v1.json`: revisao fora do Android.
- `app/src/main/assets/catalog/mvp_catalog.v1.json`: asset empacotado no app.

Nesta etapa, `MvpIngredientCatalog` tambem materializa o seed em Kotlin para testes de dominio sem parser JSON. Quando o repositório de catalogo for implementado, os testes devem garantir equivalencia entre asset JSON e modelo carregado.
