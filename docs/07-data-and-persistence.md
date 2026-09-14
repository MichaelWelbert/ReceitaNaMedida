# Dados e Persistencia

## Modelos do dominio

- ConversionRequest: quantidade, unidade de origem, unidade de destino, ingredientId opcional, perfil aplicavel.
- Unit: id, simbolo, grandeza, perfil, fator para unidade base quando aplicavel. Temperatura usa formula propria.
- Ingredient: id, nomes e aliases localizados, versao e observacao relevante.
- IngredientEquivalence: ingredientId, estado aplicavel, medida, enchimento conhecido da fonte, valor equivalente ou densidade g/ml, fonte e versao. Nao aplicar uma densidade global a todos os estados do ingrediente.
- Curadoria identifica uma referencia principal por combinacao de ingrediente, estado e medida/perfil; referencias alternativas ficam rastreaveis, sem media automatica.
- Referencias de rotulo com medida caseira declarada usam perfil proprio e nao registram capacidade em ml. Elas podem alimentar aproximacoes aprovadas, mas nao substituem referencias niveladas/cheias.
- IngredientAlias: texto, idioma, mercado opcional e ingredientId canonico; identidade nao depende da traducao. Perfil de medidas continua separado.
- Produtos distintos nao sao fundidos por semelhanca de nome nem herdam densidade automaticamente.
- ConversionResult: entrada, valor interno, unidade final, estado e referencia da densidade/equivalencia utilizada quando aplicavel.
- ConversionHistoryEntry: id, data, entrada e resultado, incluindo indicador de aproximacao.
- Historico guarda resultado calculado e versao do catalogo utilizada. Atualizar catalogo nao recalcula registros antigos; consultas nao dependem de reconstruir o resultado a partir das equivalencias atuais.
- Preferences: idioma, perfil de medidas e unidades preferidas.
- ConversionResult: valor interno, unidade exibida, texto original preservado, status de aproximacao e motivos de preservacao quando uma linha nao for convertida.
- Catalogo deve separar `productionReady` de `mvpApproximationApproved`: uma aproximacao de MVP pode ser deliberada e rastreavel mesmo sem afirmar precisao universal.

- IngredientList: texto original, itens ordenados e rendimento opcional com origem explicita, quantidade ou intervalo e unidade (porcoes, paes etc.).
- IngredientLine: id, originalText, quantidade ou alternativas, unidade, nome, qualificadores, equivalencia explicita opcional, observacoes e pendencias.
- ListConversionRequest: lista, modo de destino e ScaleMode (Multiplier ou Servings), com fator derivado; padrao Multiplier 1.
- Servings exige rendimento original e desejado positivos na mesma unidade; rendimento em intervalo oferece Multiplier.
- Forma, quando implementada, e modo alternativo de ScaleMode, sem acumular fatores.
- Resultado separa quantidade interna e unidade de exibicao, permitindo 2000 g aparecer como 2 kg.
- ConvertedIngredientList: resultados por item, com estados convertido, aproximado, mantido ou pendente. Distinguir mantido por unidade pratica (ovos/pacotes, sem alerta) de mantido por falta de dado.
- Catalogo: destino culinario preferido g/ml por ingrediente, aplicado automaticamente; referencias e cobertura precisam ser detalhadas. Densidade so e exigida quando ha mudanca de grandeza.
O modelo nao exige titulo, porcoes ou preparo. Item da lista tem identidade propria mesmo quando compartilha ingredientId com outro.

## Persistencia

Room para catalogo local e historico; schema exportado e migrations para alteracoes.
DataStore Preferences para preferencias. Repositories isolam persistencia do dominio e UI.
Seeds de ingredientes e unidades sao versionados e rastreaveis por fonte.
Catalogo vem incluido no app e suas novas versoes sao distribuidas com atualizacoes pela Play Store. Funciona offline desde a instalacao, sem download de catalogo separado ou servidor proprio.
Novas conversoes usam catalogo atual; resultados ja salvos permanecem preservados durante atualizacao.
Nao ha backend ou sincronizacao. Salvar automaticamente rascunho local com ingredientes e ajustes; nao implica biblioteca de receitas.
Draft inclui texto original, correcoes, destino, escala, rendimento e detalhes de unidade resolvidos. Restaurar entradas, sem usar resultado arredondado como base.
DraftRepository isola persistencia local. Estrategia de gravacao e retencao ainda precisam de detalhamento.
Retencao do historico e politica de aproximacao ainda precisam de definicao.
