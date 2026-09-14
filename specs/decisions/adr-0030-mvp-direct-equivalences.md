# ADR-0030: Equivalencias diretas do MVP

Status: Superseded

Substituida pela ADR-0031. Equivalencias diretas locais permanecem historicas e podem servir como fallback/teste, mas nao definem o MVP IA-first.

## Contexto

Depois de separar aproximacoes de rotulo, o catalogo ainda precisava decidir quais referencias diretas ja podem orientar o motor do MVP.

Uma equivalencia direta e diferente de densidade: `1 cup -> 200 g` pode ser usada quando a entrada tambem e `cup`, mas nao autoriza calcular qualquer volume em ml para gramas.

## Decisao

Para o MVP, aprovar como equivalencias diretas:

| Ingrediente | Referencias | Uso permitido |
| --- | --- | --- |
| Mel | `usda_sr_85264`, `usda_sr_85265` | cup e tablespoon para g |
| Acucar branco granulado | `usda_sr_85288`, `usda_sr_85287` | cup e teaspoon para g |
| Sal fino/table salt | `usda_sr_92594`, `usda_sr_92595`, `usda_sr_92596` | teaspoon, tablespoon e cup para g |
| All-purpose flour | `usda_sr_85466` | cup para g quando o texto realmente for all-purpose flour |

Todas sao aplicadas apenas quando ingrediente, estado e unidade de entrada batem com a referencia. Nao derivar g/ml nem completar unidades ausentes por proporcao quando a fonte nao fornece aquela medida diretamente.

## Derivacao controlada aprovada

Aprovar uma excecao para acucar branco granulado:

```text
1 tablespoon = 3 teaspoons
1 teaspoon de acucar branco granulado = 4,2 g
1 tablespoon de acucar branco granulado ~= 12,6 g
4 tablespoons de acucar branco granulado ~= 50 g
```

Motivo: o exemplo central do MVP usa colheres de sopa de acucar. A fonte USDA fornece teaspoon, e o perfil do app define tablespoon como 3 teaspoons. O resultado deve ser exibido como aproximado.

Esta excecao nao autoriza derivar medidas para outros ingredientes, nem para colher rasa/cheia, sem decisao especifica de curadoria.

## Adiados

Amido de milho fica fora do MVP automatico para volume -> massa porque USDA e King Arthur divergem materialmente.

Manteiga em volume -> massa fica fora deste pacote porque as fontes atuais ainda precisam de revisao de reutilizacao/metodo. Peso explicito continua funcionando.

## Consequencias

- O app ja consegue converter itens comuns sem perguntar fonte ao usuario.
- O resultado e tratado como referencia direta, nao como aproximacao de rotulo.
- A derivacao de tablespoon para acucar e tratada como aproximacao aprovada, nao referencia direta.
- Ingredientes parecidos nao herdam a equivalencia: acucar mascavo, sal grosso e farinha brasileira comum seguem suas proprias regras.
