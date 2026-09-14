# ADR-0025: Medidas praticas e multiplicador

Status: Superseded

Substituida pela ADR-0031 e pela ADR-0032. O exemplo e o motor local ficam historicos; a regra ainda vigente e apenas que ajustes matematicos locais podem ser aplicados depois da resposta estruturada da IA.

## Contexto

O usuario explicou que o app facilita cozinhar sem o medidor original e confirmou o exemplo abaixo como comportamento exato do produto.

## Decisao

No modo gramas e ml, usar ml para liquidos e g para secos. Preservar ovos e embalagens em unidades sem solicitar peso automaticamente.
Fazer 2 multiplica todos os itens quantitativos por 2, sem exigir numero de porcoes.
Manter observacoes e calcular antes de arredondar.

Esta decisao corrige a exigencia de peso para ovos e pacotes da ADR-0024. Demais regras de conversao condicional continuam.

## Exemplo de aceite

Premissas explicitas deste exemplo: xicara 240 ml, colher de sopa 15 ml, acucar branco e sal fino, colheres niveladas. Nao sao inferencias universais para qualquer receita.

| Entrada | Gramas e ml | Fazer 2 |
| --- | --- | --- |
| 1 kg de farinha de trigo aproximadamente | 1000 g aproximadamente | 2000 g aproximadamente |
| 1 e 1/2 xicara de leite morno | 360 ml | 720 ml |
| 1/2 xicara de agua morna | 120 ml | 240 ml |
| 1/2 xicara de oleo | 120 ml | 240 ml |
| 4 colheres (sopa) de acucar | aprox. 50 g | aprox. 101 g |
| 1 colher (sopa) de sal | aprox. 18 g | aprox. 36 g |
| 2 ovos | 2 ovos | 4 ovos |
| 10 g de fermento biologico seco | 10 g | 20 g |

Os nomes completos e qualificadores permanecem no resultado, inclusive leite morno e agua morna.
Acucar usa 50,4 g internamente neste exemplo; duplicacao resulta em 100,8 g, exibido como aprox. 101 g. A ADR-0030 substitui a estimativa anterior de acucar por derivacao controlada a partir de teaspoon USDA e perfil do app. Sal usa referencia direta USDA.

## Consequencias

- Modo misto nao e converter todos os itens obrigatoriamente para uma unica grandeza.
- Ovos/pacotes preservados nao geram erro ou revisao obrigatoria.
- Classificacao culinaria para destino automatico e limites do multiplicador ainda precisam ser especificados.
- Documentacao apenas; nenhuma implementacao iniciada.
