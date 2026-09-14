# ADR-0017: Titulo da receita

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Receitas coladas podem ter titulo ou comecar diretamente pelos ingredientes. Inventar um titulo a partir do primeiro ingrediente pode confundir.

## Decisao

Se a primeira linha nao tiver quantidade/unidade e parecer titulo, o app pode usa-la como titulo sugerido.

Se nao houver titulo claro, o app usa `Receita sem titulo`.

O app nao inventa titulo a partir do primeiro ingrediente.

## Consequencias

- O comportamento fica previsivel.
- O usuario pode editar o titulo depois, se quiser.
- O parser nao precisa fazer classificacao semantica agressiva para nomear receitas.
