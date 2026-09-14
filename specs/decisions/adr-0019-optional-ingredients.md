# ADR-0019: Ingredientes opcionais

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Receitas podem marcar ingredientes como opcionais. Esse marcador e parte da informacao util da receita e nao deve ser perdido durante adaptacao.

## Decisao

Ingredientes opcionais preservam o marcador `opcional` no resultado.

Se houver quantidade escalavel, ela escala normalmente. Se o item tambem for qualitativo, permanece sem escala automatica.

## Consequencias

- `canela opcional` continua opcional.
- `1 colher de cha de baunilha opcional` pode escalar, mantendo `opcional`.
- O modelo de ingrediente precisa carregar marcador de opcionalidade.
