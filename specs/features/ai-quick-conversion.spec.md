# Spec: AI Quick Conversion

Status: Implementado parcialmente

Implementado com campos separados para quantidade/medida, ingrediente e destino especifico, usando o mesmo endpoint de IA e resumo local de conversoes recentes. Permanecem pendentes avaliacao com corpus real e ajustes de qualidade do prompt/modelo.

## Objetivo

Converter um item por entrada livre usando o mesmo pipeline IA da receita adaptada.

## Entrada

Exemplos:

- `1 e 1/2 xicara de farinha para gramas`
- `meia xicara de acucar`
- `3 tbsp cocoa to grams`
- `250 ml leite para xicaras`
- `8 oz cream cheese para gramas`
- `120 g manteiga para tbsp`

## Comportamento Esperado

- Conversao rapida aceita texto livre, mas pode separar nome do ingrediente da quantidade/medida para dar mais precisao.
- O app envia o texto livre, tipo `single_item` e destino estruturado para o mesmo contrato de IA.
- A resposta e tratada como uma receita com um item.
- Resultado aparece na propria tela.
- Conversoes bem-sucedidas aparecem em um resumo local com no maximo 5 itens recentes.
- Incerteza culinaria aparece como aproximacao ou preservacao da medida original.
- A origem pode estar em portugues, ingles ou espanhol.
- O destino deve diferenciar `oz` de massa e `fl oz` de volume.
- `Minhas preferencias` e o destino padrao.
- Usuario pode escolher outra unidade apenas para aquela conversao.

## Criterios de Aceite

- Entrada de um item retorna um resultado principal.
- Resultado preserva texto original.
- Resultado marca aproximacao quando aplicavel.
- Nome do ingrediente digitado separadamente compoe a entrada enviada a IA.
- Medidas acidentais no campo de ingrediente sao tratadas como ruido.
- Nomes de produto acidentais no campo de quantidade sao tratados como ruido.
- Override para `ml`, `oz`, `fl oz`, `cup`, `tbsp` ou `tsp` chega ao backend como `specific_unit`.
- Unidades metricas simples podem ser ajustadas localmente depois da resposta.
- Entrada ambigua nao vira chute silencioso.
- Erro de endpoint mantem o texto digitado.

## Falhas

- Entrada vazia.
- Endpoint indisponivel.
- Resposta fora do schema.
- Entrada sem conteudo culinario reconhecivel.

## Dependencias

- `RecipeAiClient`.
- `StructuredRecipeValidator`.
- Tela de conversao rapida.

## Prioridade

P0.
