# Spec: AI Quick Conversion

Status: Draft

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

- Conversao rapida nao exige formulario separado para quantidade, unidade e ingrediente.
- O app envia o texto livre, tipo `single_item` e destino estruturado para o mesmo contrato de IA.
- A resposta e tratada como uma receita com um item.
- Resultado aparece na propria tela.
- Baixa confianca gera revisao pontual ou erro recuperavel.
- A origem pode estar em portugues, ingles ou espanhol.
- O destino deve diferenciar `oz` de massa e `fl oz` de volume.

## Criterios de Aceite

- Entrada de um item retorna um resultado principal.
- Resultado preserva texto original.
- Resultado marca aproximacao quando aplicavel.
- Unidades metricas simples podem ser ajustadas localmente depois da resposta.
- Entrada ambigua nao vira chute silencioso.
- Erro de endpoint mantem o texto digitado.

## Falhas

- Entrada vazia.
- Endpoint indisponivel.
- Resposta fora do schema.
- Conversao sem confidence suficiente.

## Dependencias

- `RecipeAiClient`.
- `StructuredRecipeValidator`.
- Tela de conversao rapida.

## Prioridade

P0.
