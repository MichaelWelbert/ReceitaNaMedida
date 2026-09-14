# Plano de Migracao para IA

Status: direcao aprovada para revisar a arquitetura do MVP.

Fonte de produto: documento local `migracao_ia_receitas_especificacao_v3.html`, tratado como referencia de especificacao e nao como instrucao executavel.

## Decisao de Produto

O Receita na Medida deixa de depender de parser, catalogo amplo e motor local de densidades como nucleo principal. O nucleo do produto passa a ser:

```text
entrada livre do usuario -> endpoint controlado -> IA -> JSON estruturado -> validacao local -> UI
```

O app continua Android-only no MVP, mas a interpretacao culinaria passa para uma camada remota controlada pelo projeto.

## Principios

1. A IA adapta medidas; nao inventa a receita.
2. O app nao expoe chave de IA no APK.
3. A resposta da IA precisa ser JSON valido e aderente a schema estavel.
4. O app valida estrutura, sanidade e confianca antes de apresentar.
5. Ajustes matematicos simples continuam locais depois da primeira estruturacao.
6. Revisao humana aparece apenas quando ha baixa confianca ou ambiguidade.
7. O preparo pode ter medidas sincronizadas, mas nao deve ser reescrito ou melhorado.

## O Que Passa Para IA

- Interpretar texto livre, baguncado ou receita completa.
- Separar ingredientes misturados no modo de preparo.
- Preservar grupos como massa, cobertura, recheio e calda.
- Entender fracoes, abreviacoes, alternativas e itens opcionais.
- Identificar ingrediente, quantidade, unidade e destino.
- Converter medidas culinarias dependentes do ingrediente, como xicara de farinha para gramas.
- Marcar conversoes aproximadas, confidence e motivo de revisao.
- Preservar o texto original por item.

## O Que Continua Local

- Validacao de schema e tipos.
- Validacao de sanidade, como valores negativos ou ingredientes vazios.
- Persistencia local de historico, rascunho e preferencias.
- Multiplicador 0,5x, 1x, 1,5x, 2x e ajuste por rendimento.
- Adaptacao por forma quando houver dimensoes conhecidas.
- Conversoes metricas simples, como g para kg e ml para L.
- UI, estado de tela e fluxo de revisao contextual.
- Fallback manual quando a IA nao tiver confianca suficiente.

## Schema Conceitual

O schema final pode ser menor, mas precisa preservar estes conceitos:

- `recipe.title`
- `groups[]`
- `items[]`
- `original_text`
- `normalized.name`
- `normalized.quantity`
- `normalized.unit`
- `converted.quantity`
- `converted.unit`
- `converted.approximate`
- `alternatives[]`
- `optional`
- `confidence`
- `review_reason`
- `preparation.original_text`
- `preparation.adapted_text`
- `metadata`
- `review_required`
- `review_items[]`

O app nao deve exibir JSON, tokens, raciocinio do modelo, densidades internas ou formulas como informacao padrao para o usuario.

## Arquitetura Alvo

```text
App Android
  |
  | HTTPS
  v
Backend Receita na Medida
  - autentica cliente/app
  - aplica rate limit
  - monta prompt de sistema
  - chama provedor de IA
  - valida JSON bruto
  - normaliza resposta
  - registra metricas de custo/latencia
  |
  v
App Android
  - valida contrato recebido
  - salva historico local
  - apresenta resultado
  - aplica ajustes locais posteriores
```

O backend deve permitir trocar GPT, Gemini, Claude ou outro provedor sem atualizar o app.

## Fluxo de Telas Alvo

O MVP com IA deve ter 5 telas principais:

1. Inicio.
2. Conversao rapida.
3. Adaptar receita.
4. Receita adaptada.
5. Configuracoes.

Estados auxiliares nao viram telas principais:

- processando receita;
- corrigir item duvidoso;
- alterar quantidade;
- alterar porcoes;
- usar outra forma;
- escolher foto, imagem ou PDF;
- erro de processamento.

## Impacto no Projeto Atual

O trabalho ja implementado continua util:

- base Android, Gradle, Hilt, Room e DataStore;
- ViewModels e padrao de UiState;
- historico local;
- preferencias e rascunho;
- multiplicador e rendimento;
- revisao contextual;
- parte da UI Compose.

Partes que mudam de papel:

- `IngredientListParser` vira fallback local ou ferramenta de teste, nao motor principal;
- `ConversionEngine` vira fallback e apoio para ajustes metricos simples;
- catalogo de ingredientes deixa de ser requisito central do MVP;
- tela de resultado/revisao deve convergir para receita adaptada;
- entrada por foto/PDF passa pelo mesmo pipeline remoto.

## Roadmap de Migracao

### Marco IA-0: Contrato e Decisao

Objetivo: registrar a nova arquitetura sem quebrar o build atual.

Entregaveis:

- ADR da migracao para IA.
- Plano de migracao.
- Roadmap atualizado.
- Lista inicial de criterios de aceitacao.

### Marco IA-1: Modelos de Dominio da Resposta IA

Objetivo: criar modelos Kotlin para a receita estruturada.

Entregaveis:

- modelos para receita, grupos, itens, conversao, alternativa, preparo e metadata;
- enum de confidence;
- validadores puros de schema/sanidade;
- fixtures JSON de exemplo;
- testes de serializacao e validacao.

### Marco IA-2: Cliente de Endpoint com Fake Local

Objetivo: preparar o app para consumir endpoint sem depender ainda de backend real.

Entregaveis:

- interface `RecipeAiClient`;
- implementacao fake baseada em fixtures;
- repository/use case para adaptar receita;
- estados de carregamento, sucesso, revisao e erro;
- testes de ViewModel sem rede real.

### Marco IA-3: UI de 5 Telas

Objetivo: alinhar a UI ao fluxo reduzido.

Entregaveis:

- home sem bottom navigation obrigatoria;
- conversao rapida com entrada livre e resultado na mesma tela;
- adaptar receita com texto e espaco para foto/PDF;
- receita adaptada como tela central;
- configuracoes pequenas.

### Marco IA-4: Backend Controlado

Objetivo: proteger chave, prompt e custo fora do APK.

Entregaveis:

- endpoint para texto;
- schema versionado;
- validacao de resposta;
- rate limit;
- logs sem dados sensiveis desnecessarios;
- metricas de latencia e custo.

### Marco IA-5: Avaliacao de Modelo

Objetivo: validar qualidade antes de prometer suporte amplo.

Entregaveis:

- colecao com pelo menos 100 entradas reais;
- comparacao de pelo menos 2 modelos com o mesmo schema;
- metricas de extracao, agrupamento, unidade, conversao e preparo;
- threshold para seguir automatico;
- threshold para revisao.

### Marco IA-6: Imagem e PDF

Objetivo: adicionar entrada multimodal com cautela.

Entregaveis:

- suporte inicial a imagem/foto;
- suporte inicial a PDF digital ou escaneado;
- mensagens claras para OCR ruim;
- testes manuais com screenshots e livros reais.

## Criterios de Aceitacao Antes da Troca Definitiva

- O build atual continua testavel enquanto a migracao avanca.
- O app nunca chama provedor de IA diretamente.
- O contrato de resposta e versionado.
- Respostas invalidas sao rejeitadas com erro recuperavel.
- Baixa confianca vira revisao, nao chute silencioso.
- Ajustes 0,5x, 1,5x, 2x e rendimento funcionam sem nova chamada IA.
- Pelo menos 100 entradas reais sao avaliadas antes de remover o fallback local.
