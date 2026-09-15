# Visao do Projeto

Status: rebaselined para arquitetura IA-first.

Receita na Medida e um app Android para adaptar medidas culinarias a partir de entrada livre. O usuario pode converter um item ou adaptar uma receita inteira. A interpretacao principal e feita por IA atraves de endpoint controlado; o app valida a resposta estruturada, apresenta o resultado e aplica ajustes simples depois.

O produto nao e um gerador de receitas. Ele recebe conteudo culinario existente, identifica ingredientes, preserva estrutura, adapta medidas para o destino escolhido e marca aproximacoes quando nao houver valor exato.

## Fluxos Centrais

1. Setup da cozinha: o app pre-seleciona idioma e perfil pelo aparelho; o usuario confirma ou ajusta como costuma medir.
2. Conversao rapida: o usuario informa ingrediente e medida original, usa suas preferencias ou escolhe outra unidade para aquele item, e recebe o resultado na mesma tela.
3. Adaptar receita: o usuario cola ou digita uma receita, usa suas preferencias como destino, e recebe ingredientes convertidos, grupos preservados, temperatura/forma adaptadas e preparo sincronizado quando houver base suficiente.

## Principios

- IA adapta medidas; nao inventa receita.
- Chaves, prompt de producao e selecao de modelo ficam fora do APK.
- Resposta da IA precisa ser JSON valido em schema versionado.
- App valida schema e sanidade antes de exibir sucesso.
- Incerteza culinaria aparece como aproximacao no item ou preservacao da medida original.
- Ajustes matematicos posteriores sao locais.
- Historico e preferencias sao locais.
- Perfil regional e default de destino; preferencias explicitas e overrides pontuais prevalecem.

## O Que Mudou

O MVP nao depende mais de conversoes offline deterministicas com banco local de medidas. Parser, catalogo e densidades permanecem como legado/fallback, mas nao definem o produto principal.

## Referencias

- `specs/decisions/adr-0031-ai-recipe-interpretation.md`
- `specs/decisions/adr-0033-target-profile-and-user-preferences.md`
- `docs/15-ai-migration-plan.md`
- `docs/10-implementation-roadmap.md`

VaiVolta continua referencia de organizacao Android, arquitetura por camadas e qualidade de codigo.
