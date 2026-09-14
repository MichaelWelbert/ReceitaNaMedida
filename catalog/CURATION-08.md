# Rodada 08: decisoes finais de aproximacao por rotulo para MVP

Data: 2026-09-13. Esta rodada decide quais referencias de rotulo entram como aproximacao automatica no MVP.

## Decisoes

### Aprovado para MVP: farinha de trigo comum brasileira

Usar:

```text
1/2 xicara de farinha de trigo comum brasileira ~= 50 g
1 xicara de farinha de trigo comum brasileira ~= 100 g
```

Condições:

- ingrediente resolvido como farinha de trigo comum brasileira;
- entrada sem `rasa`, `cheia`, `bem cheia` ou `compactada`;
- sem subtipo conflitante como integral, com fermento, all-purpose, bread flour ou cake flour;
- receita nao declara peso equivalente proprio.

Exibicao: sempre `aprox.` e texto original preservado.

Motivo: tres rotulos brasileiros independentes convergem em 50 g para 1/2 xicara. Para o MVP, isso e util e suficientemente rastreavel como aproximacao pratica.

### Rejeitado para automatico no MVP: polvilho doce/azedo por colher

Nao usar automaticamente:

```text
1 colher de sopa de polvilho doce = 20 g
1 colher de sopa de polvilho azedo = 20 g
```

Motivo:

- os rotulos convergem, mas nao informam metodo de enchimento;
- `20 g por colher de sopa` pode representar colher cheia ou porcao arredondada;
- ha conflito externo indicando relacao diferente;
- erro aqui pode prejudicar receitas brasileiras sensiveis.

Fallback no MVP: preservar a medida original quando nao houver peso explicito, sem bloquear os demais itens.

## Efeito pratico

Receita:

```text
1/2 xicara de farinha de trigo
1 colher de sopa de polvilho doce
```

Resultado em gramas:

```text
aprox. 50 g de farinha de trigo
1 colher de sopa de polvilho doce
```

A segunda linha nao e falha global; e preservacao deliberada por falta de referencia segura para a colher.
