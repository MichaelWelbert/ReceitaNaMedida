# Roadmap de Implementacao

Status: roadmap operacional do MVP inicial e base para a migracao para IA.

Specs, ADRs e catalogo continuam sendo a fonte de verdade para comportamento.

## Atualizacao: Migracao para IA

Depois dos 12 marcos iniciais, a direcao do produto mudou: a IA passa a ser o motor principal de interpretacao e conversao de receitas. O roadmap local ate o Marco 11 continua valido como base testavel, mas parser, catalogo e densidades deixam de ser o centro da arquitetura.

Nova fonte de direcao:

- `docs/15-ai-migration-plan.md`
- `specs/decisions/adr-0031-ai-recipe-interpretation.md`

O build atual deve continuar funcionando durante a migracao.

## Marco 0: Base de Especificacao

Status: concluido para iniciar implementacao.

Entregaveis prontos:

- Escopo do MVP em `docs/02-mvp-scope.md`.
- Requisitos em `docs/03-requirements.md`.
- Regras de negocio em `docs/05-business-rules.md`.
- Edge cases em `docs/12-edge-cases.md`.
- Catalogo MVP em `catalog/MVP-INGREDIENTS.md`.
- Seed tecnico em `catalog/seed/mvp_catalog.v1.json`.
- ADRs vigentes ate ADR-0030.
- Bootstrap Android inicial com testes unitarios passando.

Criterio de pronto:

- `node catalog/validate.mjs` passa.
- `testDebugUnitTest` passa.
- Nenhuma decisao central existe apenas em conversa.

## Marco 1: Projeto Android Operavel

Status: concluido para o MVP inicial.

Objetivo: deixar o projeto independente e facil de abrir/rodar.

Tarefas:

1. Adicionar Gradle wrapper proprio do projeto.
2. Confirmar abertura no Android Studio.
3. Ajustar `local.properties` somente local e manter ignorado.
4. Criar configuracao minima de debug/release.
5. Confirmar package `br.com.receitanamedida`.
6. Garantir que `./gradlew testDebugUnitTest` funcione sem depender do VaiVolta.

Criterio de pronto:

- `./gradlew testDebugUnitTest` passa.
- `./gradlew assembleDebug` passa.
- README explica como rodar o projeto.

## Marco 2: Seed e Catalogo Runtime

Status: implementado no nucleo; pendente uso pelas primeiras telas.

Objetivo: trocar o catalogo hardcoded por repositório carregando asset versionado, mantendo comportamento identico aos testes atuais.

Tarefas:

1. Criar modelos DTO para `mvp_catalog.v1.json`.
2. Implementar parser do asset local.
3. Criar `IngredientRepository`.
4. Implementar busca por alias com normalizacao simples.
5. Garantir equivalencia entre `catalog/seed/mvp_catalog.v1.json` e asset Android.
6. Manter `MvpIngredientCatalog` como fixture ou fallback de teste.
7. Adicionar testes para seed, aliases, desconhecidos e divergencia de assets.

Criterio de pronto:

- O motor usa repository/catalog carregado do asset.
- Nenhum valor de ingrediente fica duplicado manualmente entre seed e dominio.
- Testes cobrem aliases pt/en/es iniciais.

## Marco 3: Dominio de Conversao Rapida

Status: iniciado com conversoes explicitas basicas, temperatura, validacao e arredondamento inicial.

Objetivo: finalizar o motor para converter um ingrediente por vez.

Tarefas:

1. Completar `ConversionEngine` para massa, volume, temperatura, utensilios para ml e utensilios para g.
2. Implementar validacao de quantidade.
3. Implementar resultado convertido, aproximado, preservado, revisao e erro local.
4. Implementar arredondamento culinario separado do valor interno.
5. Implementar unidade conveniente.
6. Cobrir os casos do `catalog/MVP-INGREDIENTS.md`.

Criterio de pronto:

- Conversor rapido passa `specs/features/quick-conversion.spec.md`.
- Valor interno nao depende do texto arredondado.
- Testes cobrem resultados pequenos, aproximados e preservados.

## Marco 4: Parser de Texto de Ingredientes

Status: iniciado com parser estrutural P0 e testes dos casos principais da spec.

Objetivo: transformar linhas digitadas/coladas em entradas estruturadas sem exigir formulario.

Tarefas:

1. Criar `IngredientListParser`.
2. Suportar `1/2`, `1 1/2`, `1 e 1/2`, `1,5`, `1.5` e fracoes Unicode comuns.
3. Reconhecer unidades metricas, utensilios, contagens e embalagens.
4. Reconhecer qualificadores como rasa, cheia, bem cheia, compactada, morno, aproximadamente e opcional.
5. Reconhecer peso explicito, como `1 prato cheio (350 g)` e `2 pacotes de 50 g`.
6. Diferenciar intervalo, alternativa, soma e equivalencia explicita.
7. Preservar texto original e ordem.

Criterio de pronto:

- Passa `specs/features/recipe-import-text.spec.md`.
- Exemplo do pao do usuario parseia sem formulario.
- Erro em uma linha nao derruba a lista inteira.

## Marco 5: Conversao de Lista de Ingredientes

Status: iniciado com caso principal do pao, preservacoes MVP, pacotes, alternativas praticas e soma de volumes.

Objetivo: converter uma lista digitada/colada para modo gramas e ml, preservando itens nao convertidos.

Tarefas:

1. Criar `ConvertIngredientListUseCase`.
2. Aplicar motor por linha.
3. Converter liquidos para ml sem densidade quando entrada ja for volume.
4. Converter secos para g quando catalogo permitir.
5. Preservar ovos, pacotes, latas, potes e qualitativos.
6. Aproveitar peso explicito.
7. Manter observacoes e nomes originais.
8. Gerar pendencias apenas por item.
9. Permitir correcao pontual futura.

Criterio de pronto:

- Fixture do pao em `catalog/MVP-INGREDIENTS.md` passa.
- Polvilho em colher fica preservado.
- Amido de milho em xicara fica preservado.
- Acucar em colher de sopa resulta em `aprox.`.
- Lista parcialmente convertida continua utilizavel.

## Marco 6: Escala, Multiplicador e Rendimento

Status: iniciado com multiplicadores aprovados, fator por rendimento, contagens fracionarias e itens qualitativos preservados.

Objetivo: permitir fazer meia receita, dobrar, triplicar ou ajustar por rendimento conhecido.

Tarefas:

1. Implementar multiplicadores 0,5x, 1x, 1,5x, 2x e 3x.
2. Implementar fator por rendimento, como serve 4 -> quero 8.
3. Recalcular sempre da entrada original corrigida.
4. Multiplicar antes de arredondar.
5. Preservar contagens fracionarias.
6. Manter qualitativos sem quantidade.

Criterio de pronto:

- ADR-0025 e ADR-0026 passam como testes.
- Acucar do exemplo dobra para valor interno 100,8 g e exibe aprox. 101 g.
- Trocar fator nao acumula resultado anterior.

## Marco 7: Revisao Contextual

Status: iniciado com estado por item, motivos legiveis, preservacoes sem pendencia e correcoes pontuais por linha.

Objetivo: permitir corrigir somente o que afeta a conversao, sem transformar o app em questionario.

Tarefas:

1. Criar estado de item: convertido, aproximado, preservado, precisa revisao e invalido.
2. Expor motivo legivel para cada preservacao.
3. Permitir corrigir quantidade, unidade, ingrediente e capacidade de copo/xicara.
4. Nao perguntar peso de ovo/pacote, enchimento de polvilho sem referencia, titulo, rendimento ou forma.
5. Reaplicar conversao so no item alterado e no total da lista.

Criterio de pronto:

- Passa `recipe-review.spec.md`.
- Perguntas aparecem apenas quando mudam resultado.
- Correcoes preservam texto original e historico da linha.

## Marco 8: Persistencia Local

Status: iniciado com Room para historico curto e DataStore para preferencias e rascunho.

Objetivo: salvar rascunho, preferencias e historico curto sem conta.

Tarefas:

1. Definir Room database.
2. Criar entities para historico.
3. Criar repository de historico.
4. Criar DataStore Preferences para idioma, perfil de medidas, unidade preferida e ultimo modo.
5. Criar `DraftRepository` para texto da lista, destino, fator e correcoes.
6. Definir retencao do historico curto.
7. Criar migrations desde schema 1.

Criterio de pronto:

- Rascunho restaura apos fechar/reabrir.
- Historico nao recalcula conversoes antigas ao atualizar catalogo.
- Testes de repository passam com Room in-memory/DataStore fake.

## Marco 9: ViewModels e Estado de UI

Status: iniciado com ViewModels de conversao rapida e lista, UiState imutavel, acoes e testes com fakes.

Objetivo: conectar dominio, parser, catalogo e persistencia a estados Compose.

Tarefas:

1. Criar ViewModel de conversao rapida.
2. Criar ViewModel de lista de ingredientes.
3. Criar UiState imutavel.
4. Criar UiAction/Event para editar entrada, escolher destino, escolher multiplicador, corrigir item e restaurar rascunho.
5. Criar fakes de repositories/use cases para testes.
6. Garantir que Screen nao contenha regra de calculo.

Criterio de pronto:

- Testes de ViewModel cobrem fluxo feliz e pendencias.
- Estados sao recuperaveis.
- UI pode ser conectada sem alterar dominio.

## Marco 10: UI Compose MVP

Status: iniciado com telas Compose funcionais para lista, conversao rapida, historico e ajustes simples.

Objetivo: entregar experiencia usavel usando o plano conceitual v3, sem travar no design final.

Telas do MVP:

1. Inicio com conversao rapida e lista de ingredientes.
2. Conversao rapida.
3. Entrada de lista.
4. Resultado/revisao da lista.
5. Ajuste de quantidade por multiplicador ou rendimento conhecido.
6. Configuracoes simples.
7. Historico curto.

Regras:

- UI nao implementa calculo.
- Textos em resources.
- Componentes stateless.
- Design visual pode ser simples ate layout final.
- Seguir padroes do VaiVolta para ViewModel, UiState e componentes.

Criterio de pronto:

- Fluxo do exemplo do pao e executavel manualmente.
- Resultado parcial fica claro.
- Item preservado nao parece erro fatal.
- Tela funciona em tamanhos comuns Android.

## Marco 11: Qualidade, Acessibilidade e Release Interno

Status: concluido para build interno MVP inicial.

Objetivo: preparar build interna testavel.

Tarefas:

1. Rodar suite completa de unit, repository, ViewModel e Compose.
2. Testar acessibilidade basica: labels, contraste, fonte aumentada e toque minimo.
3. Revisar strings pt-BR.
4. Criar checklist manual de receitas.
5. Gerar build debug interna.
6. Documentar limitacoes conhecidas do MVP.

Criterio de pronto:

- `./gradlew testDebugUnitTest` passa.
- `./gradlew assembleDebug` passa.
- Checklist do fixture principal passa manualmente.

## Fora do MVP Inicial Local

Ficavam fora da primeira entrega local:

- OCR, imagem e PDF.
- IA/backend.
- Login/nuvem.
- Ads/billing.
- Alemao, russo e outros idiomas alem de pt/en/es.
- Adaptacao por forma, salvo decisao futura.
- Catalogo amplo de polvilhos/amidos/manteiga com precisao completa.
- Sincronizacao remota de catalogo.

## Ordem Recomendada de Execucao do MVP Local

1. Gradle wrapper proprio e build independente.
2. Parser/carregador real do seed JSON.
3. Alias search.
4. Conversor rapido completo.
5. Parser de lista.
6. Conversao em lote.
7. Multiplicador/rendimento.
8. Revisao contextual.
9. Persistencia local.
10. ViewModels.
11. UI Compose MVP.
12. QA e build interna.

Essa ordem reduz risco porque mantém o dominio testavel antes da UI e evita espalhar regra de ingrediente na camada visual.

## Ordem Recomendada de Migracao para IA

1. Registrar decisao de arquitetura e plano de migracao.
2. Criar modelos Kotlin da resposta estruturada da IA.
3. Criar validadores de schema e sanidade.
4. Criar fixtures JSON e cliente fake local.
5. Adaptar ViewModels para consumir `RecipeAiClient`.
6. Reduzir UI para 5 telas principais.
7. Criar backend controlado para chamada IA.
8. Avaliar pelo menos dois modelos com o mesmo schema.
9. Medir qualidade, custo e latencia com pelo menos 100 entradas reais.
10. Adicionar foto/PDF somente depois de validar texto.
