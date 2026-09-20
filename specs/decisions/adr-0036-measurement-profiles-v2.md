# ADR-0036: Perfis de Medidas Culinarias v2

Status: Accepted

## Decisao

Idioma da interface/receita e perfil culinario sao independentes. O app passa a usar os
perfis `BR_METRIC`, `US_CUSTOMARY`, `CA_METRIC_MIXED`, `UK_METRIC`, `AU_METRIC`,
`NZ_METRIC`, `JP_METRIC`, `METRIC_INTL` e `IMPERIAL_LEGACY`.

Somente os oito primeiros, exceto `IMPERIAL_LEGACY`, sao selecionaveis pelo usuario.
`IMPERIAL_LEGACY` serve para interpretar receitas antigas. Cada perfil e fechado: nao ha
variantes hibridas, perfil espanhol ou "preservar original" como preferencia persistida.

Nesta versao, os idiomas oficiais de interface e de resultado sao `pt`, `en` e `es`.
Um perfil regional nao habilita automaticamente outro idioma: por exemplo, `JP_METRIC`
pode ser usado com a interface em portugues, ingles ou espanhol.

O perfil sugerido na primeira abertura usa somente o pais do Locale do aparelho. A ordem
de prioridade e escolha manual, sugestao do Locale e `METRIC_INTL`. Nao usamos GPS, IP ou
permissao de localizacao.

As regras tecnicas vivem em `shared/measurement-profiles-v1.json`. Android o empacota como
asset; o predeploy das Functions o sincroniza para o artefato de deploy. Cliente e backend
nao repetem equivalencias tecnicas em codigo.

O contrato `recipe-adaptation-v2` envia texto, idioma de saida e `measurement_profile_id`.
O backend valida e resolve o perfil antes de orientar a IA. Conversao rapida usa o contrato
separado `measure-conversion-v2`, com campos de ingrediente, quantidade e unidade destino.

## Consequencias

- `br_metric`, `es_metric`, `us_culinary`, `us_culinary_with_scale` e
  `preserve_original` deixam de ser destinos validos.
- Preferencias antigas sao migradas para os IDs v2; `preserve_original` volta a receber a
  sugestao por Locale.
- A IA interpreta, limpa, organiza e traduz a receita; ela tambem extrai a medida de
  origem normalizada. O backend detecta o perfil de origem e calcula conversoes diretas
  com regras regionais resolvidas, conforme ADR-0037.

## Substitui

Esta decisao substitui as partes de perfil de medidas e variantes hibridas descritas nas
ADRs historicas anteriores. Elas permanecem como registro da evolucao, mas a fonte de
verdade vigente e este ADR junto de `shared/measurement-profiles-v1.json`.
