# Spec: AI Recipe Interpretation

Status: Draft

## Objetivo

Adaptar uma receita a partir de entrada livre usando endpoint de IA e resposta estruturada validada localmente.

## Entrada

- Texto colado ou digitado.
- Receita completa com ingredientes misturados no preparo.
- Lista de ingredientes limpa ou baguncada.
- Destino estruturado com perfil culinario e preferencias do usuario para secos, liquidos, temperatura, forma e idioma de saida.

Foto, screenshot e PDF usam o mesmo contrato no futuro, mas nao sao criterio da primeira entrega textual.

## Comportamento Esperado

- App envia entrada bruta, tipo de entrada e destino estruturado para `RecipeAiClient`.
- Destino padrao vem das preferencias configuradas pelo usuario no inicio.
- Cliente real chama endpoint controlado; cliente fake usa fixtures locais.
- Resposta precisa conter schema versionado.
- App valida a resposta antes de exibir.
- Ingredientes sao exibidos por grupos quando existirem.
- Texto original de cada item e preservado.
- Aproximacoes sao marcadas.
- Itens de baixa confianca geram revisao pontual.
- Modo de preparo original e preservado.
- Modo de preparo adaptado so e exibido quando retornado de forma valida.
- Temperatura e tamanho de forma sao adaptados conforme destino quando houver confianca.
- Preferencias explicitas do usuario prevalecem sobre defaults do perfil.
- Usuario pode alterar o destino apenas para uma receita sem mudar a ideia do contrato.

## Criterios de Aceite

- Receita com massa e cobertura aparece em grupos separados.
- Receita em cups/tbsp/F/inches pode ser adaptada para g/ml/C/cm.
- Receita com perfil EUA e override de secos para gramas mantem temperatura em Fahrenheit quando configurado.
- Forno, tempo, temperatura e tamanho de forma nao viram ingredientes.
- `a gosto`, `quanto baste` e opcionais nao recebem quantidade inventada.
- Alternativas continuam como alternativas.
- Item com `confidence=low` aparece com acao de revisar.
- JSON invalido gera erro recuperavel.
- Campo obrigatorio ausente gera erro recuperavel.
- Quantidade negativa, infinita ou NaN e rejeitada.
- Multiplicador 0,5x, 1,5x e 2x funciona sobre a resposta estruturada sem nova chamada IA.
- Historico salva snapshot da receita apresentada.

## Falhas

- Endpoint indisponivel.
- Timeout.
- Resposta fora do schema.
- Modelo retorna texto em vez de JSON.
- Resposta sem confidence suficiente para seguir automaticamente.

## Dependencias

- `RecipeAiClient`.
- Modelos Kotlin do schema IA.
- `StructuredRecipeValidator`.
- `AdaptRecipeUseCase`.
- Fixtures JSON.

## Prioridade

P0.
