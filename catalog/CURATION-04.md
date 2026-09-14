# Rodada 04: primeiras porcoes USDA

Data: 2026-09-13. Nove registros incorporados ao catalogo de pesquisa.

Fonte: [download oficial SR Legacy, abril de 2018](https://fdc.nal.usda.gov/fdc-datasets/FoodData_Central_sr_legacy_food_json_2018-04.zip), listado na [pagina oficial de conjuntos](https://fdc.nal.usda.gov/download-datasets/). Arquivo baixado e JSON inspecionado localmente. E uma base historica, nao uma medicao de 2026.

| FDC ID | Descricao resumida | Porcoes conferidas |
| --- | --- | --- |
| 169640 | Mel | cup 339 g; tbsp 21 g |
| 169655 | Acucar granulado | cup 200 g; tsp 4,2 g |
| 169698 | Amido de milho | cup 128 g |
| 169761 | Farinha branca all-purpose, nao enriquecida | cup 125 g |
| 173468 | Sal de mesa | cup 292 g; tsp 6 g; tbsp 18 g |

Cada registro no JSON preserva FDC ID, ID da porcao, descricao, modifier e versao da base. O campo measureUnitId e 9999 (undetermined); cup/tsp/tbsp vem do modifier original. Nao inferir capacidade em ml desse identificador.

## Decisoes

1. Guardar equivalencias diretas sem calcular densidade enquanto o perfil de utensilio nao estiver conferido.
2. Nao importar pesos de pacote, cubo ou dash como padroes universais. Pacotes e contagens continuam preservados.
3. Nao mapear acucar granulado automaticamente para todos os acucares refinados/cristais internacionais.
4. Nao fazer media entre USDA e King Arthur: farinha 125 versus 120 g/cup e amido 128 g/cup versus 28 g por quarto de cup. Divergencias exigem escolha contextual de referencia; nao demonstram sozinhas erro de uma fonte.
5. Nao transformar acordo pontual (mel 21 g/tbsp) em prova de igualdade de todos os utensilios entre fontes.

## Status

25 referencias numericas conferidas na fonte, nenhuma liberada para producao. Nove novas porcoes cobrem cinco identidades ja existentes, nao nove novos ingredientes. Nomes pt/en/es permanecem sujeitos a revisao regional.

Proximo trabalho: resolver perfil dos utensilios e selecao de referencia principal, para transformar pesquisa em equivalencias utilizaveis. Nao basta continuar aumentando a contagem.
