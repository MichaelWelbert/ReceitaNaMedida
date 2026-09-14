# Rodada 09: equivalencias diretas do MVP

Data: 2026-09-13. Esta rodada define o pacote minimo de equivalencias numericas que o motor do MVP pode usar.

## Aprovadas como referencia direta

| Ingrediente | Referencia | Uso no MVP |
| --- | --- | --- |
| Mel | USDA SR Legacy | cup e tablespoon para g |
| Acucar branco granulado | USDA SR Legacy | cup e teaspoon para g |
| Sal fino/table salt | USDA SR Legacy | teaspoon, tablespoon e cup para g |
| All-purpose flour | USDA SR Legacy | cup para g |

Essas referencias so valem quando a unidade digitada bate com a unidade da referencia. Elas nao viram densidade g/ml e nao autorizam converter ingredientes parecidos.

## Derivacao controlada aprovada

Acucar branco granulado tambem recebe uma excecao do MVP:

```text
1 teaspoon = 4,2 g
1 tablespoon = 3 teaspoons
1 tablespoon ~= 12,6 g
4 tablespoons ~= 50 g
```

Motivo: o exemplo central do produto usa `4 colheres de sopa de acucar`. A derivacao usa o perfil padrao do app e deve aparecer como `aprox.`.

Essa excecao nao vale para outros ingredientes, nem para colher rasa/cheia.

## Adiadas

| Ingrediente | Motivo |
| --- | --- |
| Amido de milho | USDA e King Arthur divergem materialmente. |
| Manteiga | Ha fonte, mas metodo/reutilizacao ainda precisam fechar antes do seed. |

## Exemplo de aceite

```text
4 colheres (sopa) de acucar -> aprox. 50 g
1 colher (sopa) de sal -> 18 g
1 cup honey -> 339 g
1 cup all-purpose flour -> 125 g
1 xicara de amido de milho -> preserva original no MVP
```
