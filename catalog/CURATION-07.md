# Rodada 07: enchimento de medida e uso de rotulos

Data: 2026-09-13. Esta rodada fecha a regra para diferenciar medida culinaria de medida declarada em rotulo.

## Problema

Rotulos brasileiros frequentemente declaram porcoes como:

- `50 g (1/2 xicara)` para farinha de trigo;
- `20 g (1 colher de sopa)` para polvilho doce ou azedo.

Essas referencias sao uteis, mas nao informam se a medida e rasa, cheia, compactada ou apenas uma porcao nutricional arredondada. Se o app tratar isso como colher rasa, pode entregar uma precisao falsa.

## Politica aprovada para o motor

O catalogo distingue dois lados:

Entrada do usuario:

- `level`: rasa/nivelada;
- `full`: cheia;
- `heaped`: bem cheia;
- `packed`: compactada;
- `unspecified`: sem indicacao.

Referencia da fonte:

- `level`;
- `full`;
- `heaped`;
- `packed`;
- `not_reported`.

Regras:

1. Entrada rasa/nivelada exige referencia `level`.
2. Entrada cheia exige referencia `full`.
3. Entrada bem cheia ou compactada exige referencia especifica.
4. Referencia `not_reported` nao satisfaz entrada rasa, cheia, bem cheia ou compactada.
5. Entrada sem indicacao pode usar referencia `level` como aproximacao quando essa for a referencia primaria selecionada.
6. Referencia de rotulo com `not_reported` so pode ser usada para entrada sem enchimento depois de aprovacao editorial por ingrediente/unidade.
7. Quando usada, referencia de rotulo gera resultado aproximado e preserva o texto original.

## Impacto nos ingredientes brasileiros

Farinha de trigo comum, polvilho doce e polvilho azedo agora tem evidencias de rotulo, mas nao ficam automaticamente prontos para qualquer texto.

Exemplos:

- `1 colher de sopa rasa de polvilho doce`: nao usa automaticamente rotulo `20 g (1 colher de sopa)`.
- `1 colher de sopa de polvilho doce`: pode usar rotulo somente se a curadoria aprovar essa aproximacao.
- `1/2 xicara de farinha de trigo`: pode usar os rotulos brasileiros como candidata a aproximacao apos revisao editorial; nao confundir com all-purpose flour.

## Arquivos atualizados

- `catalog/research/catalog.v0.1.json`: adiciona `fillResolution` e `labelServingResolution`.
- `specs/decisions/adr-0028-label-serving-and-fill-method.md`: registra a decisao.
- `docs/05-business-rules.md`, `docs/12-edge-cases.md`, `docs/07-data-and-persistence.md`, `docs/10-implementation-roadmap.md`, `docs/11-testing-quality.md`: alinham regras, dados, roadmap e testes.
- Specs de quick conversion, recipe adaptation, recipe review e ingredient library receberam criterios de aceite relacionados.

## Status

Ainda nao ha seed de producao. A etapa seguinte e escolher quais aproximacoes de rotulo entram no MVP, com testes de regressao para garantir que `rasa` e `cheia` nao sejam resolvidas por referencia `not_reported`.
