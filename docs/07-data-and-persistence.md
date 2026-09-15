# Dados e Persistencia

Status: rebaselined para arquitetura IA-first.

## Modelos de Dominio Vigentes

- `RecipeAiRequest`: entrada bruta, tipo de entrada, destino estruturado, idioma preferido e opcoes de adaptacao.
- `RecipeAdaptationTarget`: perfil regional, preferencias derivadas/condicionais de secos, liquidos, temperatura, forma e idioma de saida.
- `AdaptedRecipe`: titulo opcional, grupos, preparo, metadata e versao de schema.
- `RecipeGroup`: nome do grupo e itens ordenados.
- `AdaptedIngredientItem`: id local, texto original, ingrediente normalizado, quantidade/unidade normalizada, quantidade/unidade convertida, aproximacao, alternativa, opcional e confidence.
- `AdaptedPreparation`: texto original e texto adaptado opcional.
- `RecipeMetadata`: forma, temperatura, tempo e rendimento quando identificados.
- `ScaleState`: multiplicador ou rendimento aplicado localmente.
- `Preferences`: idioma, tema, perfil regional, flag condicional de gramas/ml, setup concluido e demais preferencias locais.
- `ConversionHistoryEntry`: snapshot da resposta apresentada, schema, data, destino, flag de aproximacao e tipo (`quick_conversion` ou `saved_recipe`).

## O Que Nao E Mais Modelo Central

Nao precisamos de banco local de medidas, densidades, aliases e equivalencias como requisito para o fluxo principal. Esses dados podem continuar no projeto como legado, fallback ou fixture, mas nao devem orientar novas features IA-first.

## Persistencia Local

Persistir localmente:

- preferencias;
- resumo curto das 5 conversoes rapidas mais recentes;
- receitas salvas pelo usuario;
- snapshots de respostas estruturadas ja apresentadas.

Quando nao houver preferencias persistidas, os defaults sao calculados localmente: tema claro, idioma do aparelho quando suportado (`pt`, `en`, `es`) e perfil inicial derivado desse idioma.

Nao persistir como produto principal:

- catalogo amplo de densidades;
- tabela editorial de ingredientes;
- prompt completo de producao;
- chave de IA;
- raciocinio do modelo.

## Room e DataStore

DataStore continua adequado para preferencias simples.

Room pode continuar para historico e snapshots estruturados. Se o historico permanecer simples, pode ser reavaliado, mas nao deve hospedar um catalogo local amplo no MVP IA.

Conversoes rapidas e receitas salvas podem compartilhar a mesma tabela enquanto forem diferenciadas por tipo e tiverem limites independentes. Conversoes rapidas funcionam apenas como recentes, limitadas a 5 itens e sem tela completa de historico. Receitas adaptadas nao sao listadas em historico automaticamente; so entram em `Minhas receitas` quando o usuario confirma o salvamento.

## Versionamento

Cada resposta salva deve conter:

- `schemaVersion`;
- destino estruturado usado;
- data/hora;
- indicador de aproximacao;
- provedor/modelo apenas se o backend retornar um identificador seguro e nao sensivel.

Atualizar prompt ou modelo no backend nao recalcula historico antigo.
