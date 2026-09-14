# Ingredientes no MVP

Status: contrato de especificacao para implementacao. O catalogo completo continua em curadoria; este arquivo define o comportamento inicial do MVP.

## Principios

1. Converter automaticamente quando a grandeza nao depender do ingrediente: g/kg, ml/l, temperatura e volume para volume com perfil definido.
2. Usar equivalencia direta somente quando ingrediente, estado e unidade de entrada batem com a referencia.
3. Usar aproximacao apenas quando a curadoria aprovou explicitamente.
4. Preservar medida original quando a conversao exigiria uma suposicao fraca.
5. Converter os demais itens da lista mesmo quando uma linha ficar preservada.

## Converte sem catalogo de ingrediente

| Entrada | Resultado |
| --- | --- |
| g, kg, mg para massa | conversao direta |
| ml, l para volume | conversao direta |
| colher/xicara para ml | usa perfil de medida selecionado |
| Celsius/Fahrenheit | conversao de temperatura |
| peso explicito no proprio texto | usa o peso informado |

Exemplo: `1 prato cheio (350 g) de queijo` em gramas usa `350 g`; nao pergunta capacidade do prato.

## Preserva como unidade pratica

| Tipo | Regra |
| --- | --- |
| ovos | preserva unidade e escala quantidade |
| pacotes, latas, potes, caixas, envelopes | preserva unidade e escala quantidade |
| itens qualitativos sem quantidade | preserva texto |
| `a gosto`, `quanto baste`, `um fio` | preserva texto |

Exemplo: `2 pacotes de queijo ralado`, fator 2, vira `4 pacotes de queijo ralado`.

## Equivalencias diretas aprovadas

Estas equivalencias usam referencias diretas. Nao derivar g/ml nem preencher unidades ausentes.

| Ingrediente resolvido | Unidade aceita | Resultado |
| --- | --- | --- |
| mel generico | 1 cup | 339 g |
| mel generico | 1 tablespoon | 21 g |
| acucar branco granulado | 1 cup | 200 g |
| acucar branco granulado | 1 teaspoon | 4,2 g |
| sal fino/table salt | 1 teaspoon | 6 g |
| sal fino/table salt | 1 tablespoon | 18 g |
| sal fino/table salt | 1 cup | 292 g |
| all-purpose flour | 1 cup | 125 g |

Limites:

- acucar mascavo, demerara, confeiteiro e cristal regional nao herdam acucar granulado;
- sal grosso, kosher, flakes e flor de sal nao herdam table salt;
- farinha de trigo brasileira comum nao herda all-purpose flour;
- colher cheia/rasa exige referencia compativel.

## Equivalencia derivada aprovada

| Ingrediente resolvido | Entrada | Resultado |
| --- | --- | --- |
| acucar branco granulado | 1 tablespoon, sem qualificador | aprox. 12,6 g |
| acucar branco granulado | 4 tablespoons, sem qualificador | aprox. 50 g |
| acucar branco granulado | 4 tablespoons, fator 2 | aprox. 101 g |

Esta e uma excecao deliberada: deriva tablespoon de teaspoon usando o perfil do app `1 tablespoon = 3 teaspoons`. Nao autoriza derivar outras unidades automaticamente.

## Aproximacao aprovada

| Ingrediente resolvido | Entrada | Resultado |
| --- | --- | --- |
| farinha de trigo comum brasileira | 1/2 xicara, sem qualificador | aprox. 50 g |
| farinha de trigo comum brasileira | 1 xicara, sem qualificador | aprox. 100 g |

Aplicar somente quando:

- o texto nao diz rasa, cheia, bem cheia ou compactada;
- nao ha subtipo conflitante;
- nao ha peso equivalente informado na receita.

## Reconhece, mas nao converte automaticamente no MVP

| Ingrediente | Entrada preservada | Motivo |
| --- | --- | --- |
| polvilho doce | colher de sopa para g | rotulo nao informa enchimento; risco de erro alto |
| polvilho azedo | colher de sopa para g | mesma restricao do polvilho doce |
| amido de milho | cup/colher para g | fontes divergem materialmente |
| manteiga | volume para massa | metodo/reutilizacao ainda nao fechados |
| queijos em pacote/unidade | pacote para g | embalagem nao tem peso universal |
| ingrediente desconhecido em volume para massa | cup/colher para g | sem referencia justificavel |

Se houver peso explicito, usar o peso. Exemplo: `350 g de queijo meia cura` converte e escala normalmente.

## Perguntas permitidas

Perguntar somente quando a resposta muda o calculo:

- ingrediente ambíguo em conversao volume -> massa;
- capacidade de copo/xicara/colher quando a conversao depende dela;
- unidade incompleta, como `colheres` sem sopa/cha, quando isso afeta resultado.

Nao perguntar:

- peso de ovo, pacote ou lata;
- titulo, rendimento ou forma para conversao simples/multiplicador;
- enchimento de polvilho no MVP, porque ainda nao existe referencia segura para resolver a pergunta.

## Testes de aceite do catalogo MVP

```text
1/2 xicara de farinha de trigo -> aprox. 50 g
1 xicara de farinha de trigo -> aprox. 100 g
1 colher de sopa de polvilho doce -> 1 colher de sopa de polvilho doce
4 colheres de sopa de acucar -> aprox. 50 g
1 colher de sopa de sal -> 18 g
1 cup honey -> 339 g
1 cup all-purpose flour -> 125 g
1 xicara de amido de milho -> preserva, salvo peso explicito
2 ovos, fator 2 -> 4 ovos
1 pacote de parmesao, fator 2 -> 2 pacotes de parmesao
```

`4 colheres de sopa de acucar` usa uma decisao explicita de curadoria. O motor nao deve inventar tablespoon por proporcao para outros ingredientes sem decisao equivalente.

## Fixture: exemplo de pao do usuario

Entrada:

```text
1 kg de farinha de trigo aproximadamente
1 e 1/2 xicara de leite morno
1/2 xicara de agua morna
1/2 xicara de oleo
4 colheres (sopa) de acucar
1 colher (sopa) de sal
2 ovos
10 g de fermento biologico seco
```

Resultado esperado no modo gramas e ml:

```text
1 kg de farinha de trigo aproximadamente
360 ml de leite morno
120 ml de agua morna
120 ml de oleo
aprox. 50 g de acucar
18 g de sal
2 ovos
10 g de fermento biologico seco
```

Com fator 2:

```text
2 kg de farinha de trigo aproximadamente
720 ml de leite morno
240 ml de agua morna
240 ml de oleo
aprox. 101 g de acucar
36 g de sal
4 ovos
20 g de fermento biologico seco
```
