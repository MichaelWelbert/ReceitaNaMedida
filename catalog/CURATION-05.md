# Rodada 05: perfis de utensilio e selecao primaria

Data: 2026-09-13. Esta rodada nao adiciona ingredientes nem novos valores numericos; ela organiza como usar as referencias ja coletadas.

## Fontes conferidas

- [NIST Metric Household](https://www.nist.gov/pml/owm/metric-household): documenta equivalentes aproximados para medidas domesticas de cozinha. A tabela lista, entre outros, teaspoon 4,9 ml, tablespoon 15 ml e cup 237 ml. Isso confirma o perfil `nist_household_rounded`, mas nao transforma esse perfil em padrao universal do app.
- [USDA FoodData Central Download Datasets](https://fdc.nal.usda.gov/download-datasets/): confirma que os dados podem ser baixados em JSON/CSV e lista SR Legacy 04/2018 como download historico oficial. As porcoes importadas na rodada 04 continuam sendo historicas, nao uma medicao nova.

## Decisoes

1. `culinary_240_15_5` virou `app_default_candidate`: candidato a perfil padrao do MVP para medidas genericas digitadas pelo usuario, com xicara 240 ml, colher de sopa 15 ml e colher de cha 5 ml.
2. Esse perfil padrao nao e atribuido a um pais, idioma ou fonte externa. Ele serve para reduzir perguntas em receitas manuais quando o texto nao declara outro perfil.
3. Referencias USDA e King Arthur preservam seus proprios perfis indefinidos. Nao converter cup dessas fontes para ml, nem derivar densidade, sem documentacao da propria fonte.
4. Equivalencia direta continua permitida quando a unidade digitada bate com a unidade da referencia. Exemplo: `1 cup` de acucar granulado pode usar uma referencia direta de `1 cup -> 200 g`; isso nao autoriza calcular `ml -> g` a partir dela.
5. Se a receita declarar capacidade explicita, como `1 xicara de 200 ml`, a capacidade declarada vence o perfil padrao para aquela conversao.

## Candidatos primarios

Entraram como candidatos primarios de pesquisa, ainda nao seed de producao:

| Ingrediente | Referencias | Motivo |
| --- | --- | --- |
| Mel | `usda_sr_85264`, `usda_sr_85265` | USDA tem licenca CC0; tablespoon coincide com King Arthur em 21 g. |
| Acucar branco granulado | `usda_sr_85288`, `usda_sr_85287` | Fonte CC0 com cup e teaspoon diretos. Nao estender para mascavo, demerara, confeiteiro ou cristal regional. |
| Sal fino/table salt | `usda_sr_92594`, `usda_sr_92595`, `usda_sr_92596` | Fonte CC0 com tsp, tbsp e cup coerentes entre si. Nao aplicar a sal grosso/flakes. |
| All-purpose flour | `usda_sr_85466` | Candidato primario para receitas que realmente usam all-purpose flour. King Arthur permanece alternativa de panificacao com 120 g/cup. |

## Selecoes adiadas

| Ingrediente | Status | Motivo |
| --- | --- | --- |
| Amido de milho | `needs_third_source_or_context` | USDA registra 128 g/cup; King Arthur registra 28 g por 1/4 cup. A divergencia e grande demais para promover sem contexto. |
| Farinha de trigo generica | `needs_market_specific_source` | Farinha de trigo em portugues nao e automaticamente all-purpose flour. |
| Polvilho doce | `needs_source` | Ingrediente vital para as receitas do usuario, mas ainda sem equivalencia redistribuivel validada. |
| Polvilho azedo | `needs_source` | Nao compartilhar equivalencia com polvilho doce ate fonte propria. |

## Efeito no motor futuro

O app deve tentar converter automaticamente usando:

1. unidade metrificada direta, quando existir;
2. equivalencia direta por unidade culinaria e ingrediente/estado resolvidos;
3. perfil padrao do app para volume -> volume;
4. densidade somente quando houver g/ml validado ou volume em ml estabelecido de forma legitima.

Se nada disso for suficiente, preservar a linha original e converter as demais. A pergunta ao usuario fica reservada para casos em que uma escolha realmente muda o resultado.
