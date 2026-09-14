# ADR-0010: Fracoes e numeros culinarios

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Receitas usam varios formatos de quantidade: decimal com virgula, decimal com ponto, fracao textual e fracao unicode.

## Decisao

O parser deve aceitar:

- `1/2`;
- `1 1/2`;
- `1,5`;
- `1.5`;
- `½`, `⅓`, `⅔`, `¼`, `¾`.

Internamente, o valor deve ser normalizado para decimal. A UI pode exibir de volta como fracao culinaria quando isso for mais natural.

## Consequencias

- O motor calcula com precisao.
- A interface pode continuar familiar para quem cozinha.
- Testes do parser precisam cobrir cada formato aceito.
