# ADR-0018: Itens qualitativos

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Receitas usam medidas qualitativas como `a gosto`, `pitada`, `fio`, `quanto baste` e semelhantes. Essas medidas dependem de paladar e contexto.

## Decisao

Itens qualitativos devem ser preservados. Eles nao convertem para gramas/ml e nao escalam automaticamente por porcao ou forma.

## Consequencias

- `sal a gosto` continua `sal a gosto`.
- `1 pitada de sal` continua como medida qualitativa.
- O app evita falsa precisao em temperos e ajustes subjetivos.
