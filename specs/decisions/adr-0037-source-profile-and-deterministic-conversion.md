# ADR-0037: Perfil de Origem e Conversao Deterministica

Status: Accepted

## Contexto

O perfil escolhido pelo usuario descreve o destino, nao a origem da receita. Pedir que o
modelo calcule toda conversao torna valores simples dependentes de uma inferencia opaca e
permite que uma origem incerta seja tratada como exata.

## Decisao

A IA permanece responsavel por interpretar a entrada: limpar ruido, identificar titulo,
ingredientes e preparo, traduzir texto e extrair `normalized_quantity` e
`normalized_unit` da medida de origem. Ela informa uma hipotese em
`source_measurement`, mas deixa os campos convertidos nulos.

O backend aplica dois componentes antes de responder ao app:

1. `SourceProfileDetector` procura evidencias objetivas na receita, como `fl oz`,
   Fahrenheit, Gas Mark, unidades japonesas e colher australiana. Quando nao houver
   evidencia suficiente, ele preserva o perfil de origem como desconhecido.
2. `ConversionEngine` calcula apenas grandezas diretas: massa, volume e temperatura,
   usando as equivalencias versionadas em `shared/measurement-profiles-v1.json`.

Se uma conversao depender de densidade, ingrediente, forma ou convencao de origem ainda
nao comprovada, o motor preserva a medida original e nao cria um valor convertido. O
campo `approximate` continua reservado para uma aproximacao explicitamente presente na
fonte ou indicada pela interpretacao da IA, nunca para mascarar uma conversao sem base.

`source_measurement` registra `profile_id`, `confidence` e as evidencias usadas pelo
detector. O Android salva esse snapshot junto com a receita, embora a UI nao precise
exibi-lo nesta etapa.

## Consequencias

- Conversoes diretas passam a ser reproduziveis, testaveis e independentes do modelo.
- O perfil de destino nunca e usado para supor a origem da receita.
- `IMPERIAL_LEGACY` pode ser detectado, mas segue nao selecionavel pelo usuario.
- O contrato externo continua em `recipe-ai-v1` durante a transicao; os campos novos sao
  opcionais para preservar snapshots antigos.
- Um catalogo de referencias de ingredientes, com densidade e aliases validados, e uma
  evolucao separada. Somente depois dele o motor podera converter volume e massa de modo
  deterministico para ingredientes conhecidos.
