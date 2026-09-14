# ADR-0028: Rotulo nutricional separado de enchimento da medida

Status: Superseded

Substituida pela ADR-0031. Curadoria de rotulos e enchimento permanece como historico/fallback, nao como requisito do MVP IA-first.

## Contexto

Durante a curadoria do catalogo, encontramos rotulos brasileiros que declaram equivalencias como `50 g (1/2 xicara)` para farinha de trigo e `20 g (1 colher de sopa)` para polvilhos.

Essas informacoes ajudam o app, mas nao dizem se a medida e rasa, cheia, compactada ou apenas uma porcao nutricional arredondada. Usar esse dado como se fosse `colher rasa` pode gerar erro justamente nos ingredientes em que a conversao e mais sensivel.

## Decisao

Tratar medida caseira de rotulo como uma categoria propria de referencia: `brand_label_declared_household`.

Essa categoria:

- nao define capacidade em ml;
- nao satisfaz automaticamente entradas com `rasa`, `cheia`, `bem cheia` ou `compactada`;
- pode ser usada como aproximacao para entrada sem enchimento somente quando a curadoria aprovar a combinacao ingrediente/unidade;
- deve preservar o texto original e marcar o resultado como aproximado quando usada.

O catalogo passa a distinguir:

- enchimento do texto digitado: `level`, `full`, `heaped`, `packed`, `unspecified`;
- enchimento conhecido da fonte: `level`, `full`, `heaped`, `packed`, `not_reported`;
- perfil de medida volumetrica;
- referencia de rotulo sem perfil volumetrico.

## Consequencias

- O app evita transformar rotulo nutricional em precisao falsa.
- Ingredientes brasileiros vitais podem avancar na curadoria sem bloquear ate achar uma fonte perfeita.
- O motor precisa carregar o status de aproximacao no resultado.
- Specs e testes devem cobrir que `colher rasa` nao usa referencia `not_reported`.

## Exemplos

`1 colher de sopa rasa de polvilho doce`:

- nao usa automaticamente rotulo `20 g (1 colher de sopa)`;
- precisa de referencia nivelada ou preserva original.

`1 colher de sopa de polvilho doce`, sem enchimento:

- pode usar referencia de rotulo apenas se a curadoria aprovar;
- resultado deve aparecer como aproximado.

`1/2 xicara de farinha de trigo`, sem enchimento:

- pode usar evidencia de rotulos brasileiros como candidata a aproximacao depois de revisao editorial;
- nao deve ser confundida com all-purpose flour norte-americana.
