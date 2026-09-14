# ADR-0021: Medidas equivalentes informadas na receita

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Uma receita pode apresentar a mesma quantidade em duas medidas, como `1 xicara de farinha (120 g)`. A equivalencia pode refletir o preparo especifico do ingrediente.

## Decisao

Interpretar medidas explicitamente equivalentes como um unico item, sem somar suas quantidades. Ao adaptar, aplicar o mesmo fator a ambas.

Priorizar a equivalencia fornecida pela receita para conversoes desse item. Preservar o texto original.

## Consequencias

- O modelo deve vincular as medidas equivalentes ao mesmo item.
- Dobrar `1 xicara de farinha (120 g)` produz `2 xicaras de farinha (240 g)`.
- A equivalencia local nao modifica a densidade global na biblioteca.
