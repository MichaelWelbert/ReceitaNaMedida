# ADR-0033: Perfil de Destino com Preferencias do Usuario

Status: aceito

## Contexto

Converter uma receita inteira e converter um item avulso usam o mesmo problema central: interpretar uma entrada culinaria e adaptar medidas para um destino. A diferenca esta na granularidade e no contexto.

Tambem ficou claro que um perfil regional fixo nao representa a cozinha real da pessoa. Um usuario pode estar seguindo receitas dos EUA, mas ter balanca e preferir ingredientes secos em gramas; outro pode querer temperatura em Fahrenheit, forma em inches e liquidos em ml.

## Decisao

O contrato de adaptacao passa a tratar o destino como objeto estruturado, nao como string simples.

O produto deve pedir as preferencias da cozinha do usuario no inicio da experiencia. Essas preferencias viram o destino padrao para conversao rapida e adaptacao de receita.

Antes da escolha manual, o app deriva defaults do aparelho:

- tema inicial: claro;
- idioma inicial: idioma do aparelho quando suportado (`pt`, `en`, `es`), com fallback para `pt-BR`;
- perfil inicial: acompanha o idioma inicial (`pt` -> Brasil, `es` -> Paises em espanhol, `en` -> Estados Unidos).

O destino combina:

- `profile`: default regional ou operacional, como `br_metric`, `us_culinary` ou `preserve_original`.
- `dry_ingredients`: preferencia para ingredientes secos.
- `liquids`: preferencia para liquidos.
- `temperature`: preferencia de temperatura.
- `pan_size`: preferencia para forma/assadeira.
- `output_language_tag`: idioma principal da resposta.
- `specific_unit`: unidade especifica opcional, usada principalmente em conversao de item avulso.

O perfil fornece defaults regionais. Preferencias transversais so aparecem quando fazem sentido para o perfil; por exemplo, `usar gramas/ml` aparece para perfis com cups/colheres.

## Regras

1. A IA interpreta a origem; o usuario escolhe o destino.
2. Receita inteira e item avulso usam o mesmo pipeline.
3. Item avulso deve oferecer `minhas preferencias` como default e unidades especificas como override local.
4. Receita inteira deve adaptar tambem temperatura, forma e preparo quando houver confianca.
5. `oz` deve ser tratado como massa; `fl oz` deve ser tratado como volume.
6. Conversoes dependentes de densidade, marca, corte ou contexto ausente devem ser aproximadas ou exigir revisao.
7. O app deve preservar o texto original e nao inventar quantidade ausente.
8. Preferencias escolhidas no setup nao devem impedir override pontual em uma conversao.
9. Em item avulso com campos separados, nome do ingrediente e quantidade/medida têm autoridade separada.
10. Medidas digitadas no campo de ingrediente devem ser ignoradas para quantidade.
11. Ingredientes digitados no campo de quantidade devem ser ignorados para nome do item.
12. A primeira opcao apresentada no setup deve vir pre-selecionada a partir do idioma do aparelho.
13. O tema default e claro; `Sistema` e uma escolha explicita de configuracao.

## Consequencias

- `grams_and_ml` deixa de ser o unico destino mental do produto.
- A UI deve evoluir de presets simples para preferencias editaveis.
- A primeira abertura deve explicar e coletar as preferencias principais da cozinha.
- A tela de converter item deve separar, quando util, nome do ingrediente, medida original e destino.
- O contrato pode enviar `item_name_text` e `quantity_text` para reduzir ambiguidade de campos misturados.
- Historico deve salvar o destino aplicado junto com a resposta.
- Testes precisam cobrir receitas BR, US e casos mistos com overrides.
- O backend deve manter compatibilidade temporaria com `target` legado em string.
