# Dados e Persistencia

O app usa Room para o histórico e DataStore para preferências e sessões.

## Modelos de domínio

- `UserMeasurementPreference`: `profileId` e indicacao de escolha manual; nao persiste unidades derivadas.
- `MeasurementProfile`: regra regional resolvida a partir da fonte compartilhada versionada.
- `AdaptedRecipe`: titulo opcional, perfil de origem detectado, grupos, preparo, metadata e versao de schema.
- `SourceMeasurement`: perfil de origem, confianca e evidencias do detector usadas no snapshot.
- `RecipeGroup`: nome do grupo e itens ordenados.
- `AdaptedIngredientItem`: id local, texto original, ingrediente normalizado, quantidade/unidade normalizada, quantidade/unidade convertida, aproximacao, alternativa, opcional e confidence.
- `AdaptedPreparation`: texto original e texto adaptado opcional.
- `RecipeMetadata`: forma, temperatura de origem e de destino, tempo e rendimento quando identificados.
- `RecipeScale`: fator definido pelo multiplicador ou pela proporção entre rendimentos.
- `UserPreferences`: idioma, tema, perfil regional e situação da configuração inicial.
- `ConversionHistoryEntry`: registro lido pelo app. Inclui o resultado em texto e a receita estruturada quando o item pertence à biblioteca.
- `HistorySnapshot`: título ou entrada, receita e tipo de registro para gravação.
- `EntitlementState`: plano, saldo de adaptacoes e limite de receitas salvas devolvidos pelo backend; e cache de UI, nao autoridade.

## O Que Nao E Mais Modelo Central

Nao precisamos de banco local de medidas, densidades, aliases e equivalencias como requisito para o fluxo principal. Esses dados podem continuar no projeto como legado, fallback ou fixture, mas nao devem orientar novas features IA-first.

## Persistencia Local

Persistir localmente:

- preferencias;
- resumo curto das 5 conversoes rapidas mais recentes;
- receitas salvas pelo usuario;
- snapshots de respostas estruturadas ja apresentadas.

Quando nao houver preferencias persistidas, os defaults sao calculados localmente: tema claro, idioma do aparelho quando suportado (`pt`, `en`, `es`) e perfil inicial sugerido pelo pais do Locale do aparelho.

Nao persistir como produto principal:

- catalogo amplo de densidades;
- tabela editorial de ingredientes;
- prompt completo de producao;
- chave de IA;
- raciocinio do modelo.

## Histórico e preferências

A tabela `conversion_history` guarda dois tipos de registro. Um item `quick_conversion` conserva a prévia em texto. Uma receita `saved_recipe` guarda a versão apresentada em JSON, com o rendimento escolhido. O mapeador em `data/history` também consegue abrir receitas antigas em texto. A pesquisa usa o título e o conteúdo legível da receita.

A inserção de um ingrediente e o descarte de conversões antigas ocorrem na mesma transação. O limite de cinco itens vale só para as conversões rápidas. A biblioteca recebe uma receita quando a pessoa confirma o salvamento.

O limite de receitas salvas vem do plano informado pelo servidor. O DAO confere a quantidade e insere o registro na mesma transação. Se o plano mudar, as receitas já salvas continuam acessíveis. O limite afeta as próximas gravações.

As versões 1 e 2 do esquema estão em `app/schemas`. O teste `RecipeDatabaseMigrationTest` cria um banco com o esquema antigo e verifica a leitura da entrada após aplicar a migração 1 → 2.

As preferências e os horários de sessão dos anúncios continuam no DataStore. Os repositórios atualizam as respectivas chaves no mesmo arquivo.

## Estado remoto de uso

Firestore guarda o entitlement e os contadores de uso por UID autenticado. O documento de uso separa periodo diario Free, creditos Rewarded e periodo mensal Premium. A Cloud Function atualiza os campos em transacao e retorna o estado ao app; a base local nao e usada para autorizar adaptacoes.

## Versionamento

Cada resposta salva deve conter:

- `schemaVersion`;
- destino estruturado usado;
- data/hora;
- indicador de aproximacao;
- provedor/modelo apenas se o backend retornar um identificador seguro e nao sensivel.

Atualizar prompt ou modelo no backend nao recalcula historico antigo.
