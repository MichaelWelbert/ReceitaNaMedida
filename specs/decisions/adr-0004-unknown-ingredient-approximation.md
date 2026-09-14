# ADR-0004: Ingrediente desconhecido com aproximacao simples

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Volume para massa depende de densidade. Sem IA no MVP, a biblioteca local precisa ser robusta, mas ainda assim sempre havera ingredientes fora da lista.

Nao converter um item pode impedir o usuario de fazer a receita. Ao mesmo tempo, expor varias opcoes tecnicas atrapalha a simplicidade do app.

## Decisao

Quando o ingrediente nao estiver na biblioteca, o app oferece apenas duas opcoes:

- usar aproximacao;
- manter medida original.

Se o usuario escolher aproximacao, o app escolhe internamente uma categoria aproximada, marca o resultado como `aprox.` e preserva a medida original.

## Consequencias

- O fluxo continua simples.
- A receita nao fica bloqueada por um ingrediente ausente.
- O app nao finge precisao.
- A biblioteca de ingredientes continua sendo P0.
- Precisamos implementar categorias internas de aproximacao e bons aliases.
