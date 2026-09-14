# ADR-0020: Intervalos de quantidade, tempo e temperatura

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Receitas podem informar intervalos como `2 a 3 xicaras`, `10-12 minutos` e `180-200 graus Celsius`.

## Decisao

Preservar os dois limites do intervalo. Para ingredientes escalaveis, aplicar o fator aos dois limites.

Tempo nao escala. Temperatura nao escala, mas pode ter ambos os limites convertidos entre Celsius e Fahrenheit quando solicitado.

## Consequencias

- O modelo deve representar limites inferior e superior, preservando o texto original.
- Nao escolher automaticamente um limite nem substituir por media.
- Arredondamento de exibicao segue as regras culinarias, mantendo precisao interna.
- Dobrar `2 a 3 xicaras` produz `4 a 6 xicaras`.
