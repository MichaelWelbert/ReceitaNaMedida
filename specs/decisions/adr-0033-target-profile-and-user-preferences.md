# ADR-0033: Perfil de Destino com Preferencias do Usuario

Status: aceito

## Contexto

Converter uma receita inteira e converter um item avulso usam o mesmo problema central: interpretar uma entrada culinaria e adaptar medidas para um destino. A diferenca esta na granularidade e no contexto.

Tambem ficou claro que um perfil regional fixo nao representa a cozinha real da pessoa. Um usuario pode estar seguindo receitas dos EUA, mas ter balanca e preferir ingredientes secos em gramas; outro pode querer temperatura em Fahrenheit, forma em inches e liquidos em ml.

## Decisao

O contrato de adaptacao passa a tratar o destino como objeto estruturado, nao como string simples.

O destino combina:

- `profile`: default regional ou operacional, como `br_metric`, `us_culinary` ou `preserve_original`.
- `dry_ingredients`: preferencia para ingredientes secos.
- `liquids`: preferencia para liquidos.
- `temperature`: preferencia de temperatura.
- `pan_size`: preferencia para forma/assadeira.
- `output_language_tag`: idioma principal da resposta.

O perfil fornece defaults, mas qualquer preferencia explicita do usuario prevalece.

## Regras

1. A IA interpreta a origem; o usuario escolhe o destino.
2. Receita inteira e item avulso usam o mesmo pipeline.
3. Item avulso pode pedir uma unidade especifica quando a UI oferecer essa opcao.
4. Receita inteira deve adaptar tambem temperatura, forma e preparo quando houver confianca.
5. `oz` deve ser tratado como massa; `fl oz` deve ser tratado como volume.
6. Conversoes dependentes de densidade, marca, corte ou contexto ausente devem ser aproximadas ou exigir revisao.
7. O app deve preservar o texto original e nao inventar quantidade ausente.

## Consequencias

- `grams_and_ml` deixa de ser o unico destino mental do produto.
- A UI deve evoluir de presets simples para preferencias editaveis.
- Historico deve salvar o destino aplicado junto com a resposta.
- Testes precisam cobrir receitas BR, US e casos mistos com overrides.
- O backend deve manter compatibilidade temporaria com `target` legado em string.
