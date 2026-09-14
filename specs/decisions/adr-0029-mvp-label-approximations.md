# ADR-0029: Aproximacoes de rotulo no MVP

Status: Superseded

Substituida pela ADR-0031. Aproximacoes de rotulo do catalogo local nao orientam mais o fluxo principal.

## Contexto

ADR-0028 separou rotulo nutricional de enchimento da medida. Ainda faltava decidir quais evidencias de rotulo poderiam entrar no MVP como aproximacao automatica.

O objetivo do app e ajudar a pessoa a cozinhar sem pedir tudo manualmente, mas sem entregar uma conversao falsa como se fosse exata.

## Decisao

Para o MVP:

1. Aprovar farinha de trigo comum brasileira como aproximacao automatica quando a entrada estiver sem qualificador de enchimento.
2. Nao aprovar polvilho doce ou polvilho azedo medidos em colher de sopa por rotulo como conversao automatica no MVP.

## Farinha de trigo comum brasileira

Usar como aproximacao:

```text
1/2 xicara de farinha de trigo comum BR ~= 50 g
1 xicara de farinha de trigo comum BR ~= 100 g
```

Aplicar somente quando:

- o ingrediente foi resolvido como farinha de trigo comum brasileira;
- a receita nao informa peso equivalente proprio;
- a entrada nao diz rasa, cheia, bem cheia ou compactada;
- nao ha subtipo conflitante, como integral, com fermento, all-purpose, bread flour ou cake flour.

Exibir com `aprox.` e preservar o texto original.

## Polvilho doce e azedo

Nao converter automaticamente:

```text
1 colher de sopa de polvilho doce -> nao usar automaticamente 20 g
1 colher de sopa de polvilho azedo -> nao usar automaticamente 20 g
```

Motivos:

- os rotulos convergem em `20 g (1 colher de sopa)`;
- mas isso pode representar colher cheia, porcao nutricional arredondada ou convencao de rotulo;
- ha conflito externo indicando outra relacao de colher;
- falta metodo de enchimento.

Quando houver peso explicito, usar o peso. Quando houver apenas colher, preservar a medida original e converter os demais itens.

## Consequencias

- O MVP ganha cobertura util para uma medida muito comum de farinha de trigo em receitas brasileiras.
- Polvilhos continuam reconhecidos como ingredientes, mas sem conversao automatica de colher para gramas.
- O motor precisa suportar aproximacao aprovada por ingrediente/unidade, separada de `productionReady`.
