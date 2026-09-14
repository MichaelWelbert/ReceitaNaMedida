# ADR-0005: Unidade ambigua colher/colheres

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Receitas podem escrever a unidade de forma completa ou abreviada. `Colher de sopa`, `colher de cha`, `tbsp` e `tsp` sao explicitas. Ja `3 colheres de manteiga` pode estar incompleto.

Errar colher de sopa e colher de cha altera muito a receita.

## Decisao

O parser classifica unidades ambiguas por confianca:

- `Exact`: unidade explicita;
- `Suggested`: unidade inferida com pista forte;
- `NeedsReview`: unidade ambigua sem seguranca.

Quando a unidade for `Suggested`, a revisao mostra a sugestao pre-selecionada e pede confirmacao. Quando for `NeedsReview`, o app pergunta de forma simples se e colher de sopa ou de cha.

## Consequencias

- O app usa informacao que ja consta na receita quando ela existe.
- O app evita adivinhar em ingredientes sensiveis.
- A revisao continua pontual, sem virar formulario grande.
