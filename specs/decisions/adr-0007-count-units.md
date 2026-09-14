# ADR-0007: Itens de contagem

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Receitas usam itens contaveis como ovos, bananas, limoes, laranjas e unidades semelhantes. Esses itens podem escalar com a receita, mas converter automaticamente para gramas pode piorar a experiencia.

## Decisao

Itens de contagem escalam por fator, mas nao convertem para gramas por padrao.

Quando o resultado for quebrado, o app usa arredondamento culinario e deixa claro o valor.

## Consequencias

- `2 ovos` dobrando vira `4 ovos`.
- `1 ovo` em meia receita pode virar `1/2 ovo`.
- Conversao para peso pode ser evolucao futura com equivalencias especificas, mas nao entra como comportamento padrao.
