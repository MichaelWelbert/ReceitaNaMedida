# Roadmap de Implementacao

Status: rebaselined para MVP IA-first.

O roadmap anterior local, baseado em parser, catalogo e densidades, foi concluido como base tecnica, mas nao orienta mais o produto principal. A partir da ADR-0031, o caminho vigente e construir o app em torno de endpoint de IA, schema estruturado e validacao local.

## Marco IA-0: Rebaseline de Specs

Status: em andamento.

Objetivo: remover a ambiguidade entre MVP local e MVP IA-first.

Entregaveis:

- ADR-0031 vigente.
- ADR-0033 vigente para perfil de destino e preferencias.
- Escopo, requisitos, regras, dados, testes e roadmap atualizados.
- Specs antigas de parser/catalogo marcadas como substituidas.
- Plano de migracao em `docs/15-ai-migration-plan.md`.

Criterio de pronto:

- Documentos centrais nao tratam banco local de medidas como nucleo do MVP.
- Documentos centrais nao tratam `g/ml` como unico destino possivel.
- Proximo marco pode ser implementado sem depender do catalogo local.

## Marco IA-1: Schema e Modelos Kotlin

Objetivo: criar o contrato da resposta IA dentro do app.

Entregaveis:

- schema JSON v1 documentado.
- modelos de destino estruturado para perfil e preferencias do usuario.
- modelos Kotlin serializaveis para receita, grupos, itens, preparo, metadata e aproximacao.
- enum/representacao de confidence.
- fixtures JSON de sucesso, aproximacao, preservacao e erro estrutural.
- testes de parse e validacao.

Criterio de pronto:

- O app parseia fixture IA sem rede.
- Resposta invalida e rejeitada.
- Aproximacoes ficam marcadas no item, sem abrir fluxo de revisao.

## Marco IA-2: Validadores e Use Case

Objetivo: transformar resposta IA em estado seguro para UI.

Entregaveis:

- `StructuredRecipeValidator`.
- `AdaptRecipeUseCase`.
- mapeamento de erros recuperaveis.
- aplicacao local de multiplicador/rendimento sobre resposta estruturada.
- testes puros de dominio.

Criterio de pronto:

- Nenhuma resposta vai para UI sem validacao.
- Ajustes locais nao chamam IA novamente.

## Marco IA-3: Cliente de Endpoint com Fake Local

Objetivo: preparar o app para rede sem depender do backend real no desenvolvimento.

Entregaveis:

- interface `RecipeAiClient`.
- implementacao fake baseada em fixtures.
- estados loading/success/review/error.
- ViewModels atualizados para consumir o cliente/use case.

Criterio de pronto:

- Fluxo completo funciona com fixture local.
- Testes de ViewModel nao usam rede.

## Marco IA-4: UI IA-First

Objetivo: reduzir o app para as 5 telas principais do novo fluxo.

Telas:

1. Inicio.
2. Setup de preferencias da cozinha.
3. Conversao rapida.
4. Adaptar receita.
5. Receita adaptada.
6. Configuracoes.

Entregaveis:

- design system terracota aplicado ao tema Compose;
- Home redesenhada com acoes principais e acesso ao historico/configuracoes;
- remover dependencia conceitual de lista/revisao obrigatoria;
- setup inicial de preferencias da cozinha com default pelo idioma do aparelho;
- persistencia de setup concluido, preset escolhido, idioma, tema e preferencias condicionais;
- resultado na mesma tela para conversao rapida;
- receita adaptada como tela central;
- aproximacoes exibidas inline no resultado.

Criterio de pronto:

- Usuario cola uma receita e ve uma receita adaptada a partir de fixture.
- Usuario ve perfil/preferencias pre-selecionados pelo aparelho antes de adaptar receita ou item.
- Conversao rapida permite `minhas preferencias` ou override de unidade para o item.
- App nao exibe setup inicial novamente depois que as preferencias foram salvas.
- Usuario aplica 0,5x/1,5x/2x sem nova chamada.

## Marco IA-5: Backend Texto

Objetivo: criar endpoint controlado para interpretacao textual.

Entregaveis:

- endpoint de texto;
- prompt de sistema no backend;
- chamada a pelo menos um provedor;
- validacao server-side do JSON bruto;
- rate limit e tratamento de erro;
- metricas de latencia/custo/falha.

Criterio de pronto:

- APK nao contem chave nem prompt completo.
- App troca fake por cliente real via configuracao.

## Marco IA-6: Avaliacao de Qualidade

Objetivo: decidir se a IA esta boa o suficiente para fluxo automatico.

Entregaveis:

- corpus com pelo menos 100 entradas reais;
- comparacao de pelo menos 2 modelos;
- metricas separadas de extracao, agrupamento, unidade, conversao, preparo e aproximacao;
- thresholds para sucesso automatico, preservacao adequada e erro tecnico.

Criterio de pronto:

- Decisao de modelo documentada.
- Custo medio e latencia media conhecidos.

## Marco IA-7: Entrada Multimodal

Objetivo: adicionar foto, screenshot e PDF depois do texto estar confiavel.

Entregaveis:

- envio de imagem/PDF para o mesmo pipeline;
- mensagens claras para OCR ruim ou imagem ilegivel;
- testes manuais com livro, screenshot e PDF.

Criterio de pronto:

- Foto/PDF nao cria caminho paralelo de interpretacao dentro do app.

## Detalhamento Proposto de IA-5 e IA-6

Status: em andamento. A [ADR-0034](../specs/decisions/adr-0034-grounded-recipe-adaptation.md) e a [arquitetura de requests](16-ai-request-architecture.md) detalham a evolucao da confiabilidade em cinco entregas:

1. Consolidar regras e exemplos do prompt em camadas. Implementado no backend textual.
2. Detalhar ajustes de schema e compatibilidade com Android/historico.
3. Aplicar o prompt na chamada existente e revisar pre-processamento que possa apagar conteudo. Implementado para entrada textual.
4. Avaliar extracao, traducao, conversao e incerteza usando o corpus.
5. Registrar qualidade, consumo, latencia e versoes antes da ativacao.

Essa proposta complementa os marcos de backend e qualidade com uma unica chamada IA, sem acrescentar motor de conversao no backend. Nao reinicia os marcos de UI; avaliacao com corpus e schema futuro seguem pendentes.

## Legado Removido

O motor local de conversao, parser local, catalogo seed e testes acoplados foram removidos do app. A base restante fica pronta para receber schema IA, fake client e validadores sem competir com a arquitetura anterior.
