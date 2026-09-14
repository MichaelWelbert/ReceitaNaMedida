# Dados e Persistencia

Status: rebaselined para arquitetura IA-first.

## Modelos de Dominio Vigentes

- `RecipeAiRequest`: entrada bruta, tipo de entrada, destino estruturado, idioma preferido e opcoes de adaptacao.
- `RecipeAdaptationTarget`: perfil regional, preferencias derivadas/condicionais de secos, liquidos, temperatura, forma e idioma de saida.
- `AdaptedRecipe`: titulo opcional, grupos, preparo, metadata, flags de revisao e versao de schema.
- `RecipeGroup`: nome do grupo e itens ordenados.
- `AdaptedIngredientItem`: id local, texto original, ingrediente normalizado, quantidade/unidade normalizada, quantidade/unidade convertida, aproximacao, alternativa, opcional, confidence e motivo de revisao.
- `AdaptedPreparation`: texto original e texto adaptado opcional.
- `RecipeMetadata`: forma, temperatura, tempo e rendimento quando identificados.
- `ReviewItem`: referencia ao item, motivo e campos editaveis.
- `ScaleState`: multiplicador ou rendimento aplicado localmente.
- `Preferences`: idioma, tema, perfil regional, flag condicional de gramas/ml, setup concluido e demais preferencias locais.
- `Draft`: entrada bruta, destino, resposta parcial opcional, correcoes e estado da tela.
- `ConversionHistoryEntry`: snapshot da resposta apresentada, schema, data, destino e flags de aproximacao/revisao.

## O Que Nao E Mais Modelo Central

Nao precisamos de banco local de medidas, densidades, aliases e equivalencias como requisito para o fluxo principal. Esses dados podem continuar no projeto como legado, fallback ou fixture, mas nao devem orientar novas features IA-first.

## Persistencia Local

Persistir localmente:

- preferencias;
- rascunho;
- historico curto;
- correcoes pontuais feitas pelo usuario;
- snapshots de respostas estruturadas ja apresentadas.

Quando nao houver preferencias persistidas, os defaults sao calculados localmente: tema claro, idioma do aparelho quando suportado (`pt`, `en`, `es`) e perfil inicial derivado desse idioma.

Nao persistir como produto principal:

- catalogo amplo de densidades;
- tabela editorial de ingredientes;
- prompt completo de producao;
- chave de IA;
- raciocinio do modelo.

## Room e DataStore

DataStore continua adequado para preferencias e rascunho simples.

Room pode continuar para historico e snapshots estruturados. Se o historico permanecer simples, pode ser reavaliado, mas nao deve hospedar um catalogo local amplo no MVP IA.

## Versionamento

Cada resposta salva deve conter:

- `schemaVersion`;
- destino estruturado usado;
- data/hora;
- indicador de revisao;
- indicador de aproximacao;
- provedor/modelo apenas se o backend retornar um identificador seguro e nao sensivel.

Atualizar prompt ou modelo no backend nao recalcula historico antigo.
