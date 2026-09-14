# Testes e Qualidade

Status: rebaselined para arquitetura IA-first.

## Contrato IA

- Parse de fixtures JSON validas.
- Rejeicao de JSON invalido.
- Rejeicao de campos obrigatorios ausentes.
- Rejeicao de quantidades negativas, infinitas ou NaN.
- Preservacao de `original_text`.
- Confidence baixa gerando revisao.
- Alternativas e opcionais preservados.
- Preparo original preservado.
- Preparo adaptado aceito somente quando presente e valido.

## Dominio Local

- Multiplicador aplicado sobre valores estruturados originais.
- Rendimento conhecido substitui multiplicador, sem acumular fator.
- Conversoes metricas simples g/kg e ml/L.
- Itens qualitativos ou sem quantidade permanecem preservados.
- Revisoes pontuais alteram apenas o item afetado.

## ViewModels

- Estados loading, sucesso, revisao e erro.
- Fake de `RecipeAiClient` para testes sem rede.
- Falha de endpoint nao apaga entrada.
- Rascunho restaura entrada e destino.
- Historico salva snapshot apresentado.

## Backend e Modelo

Antes de liberar IA real:

- testar pelo menos 100 entradas reais;
- comparar pelo menos 2 modelos com mesmo schema e prompt;
- medir extracao correta, agrupamento, unidade, conversao, preparo e revisao;
- registrar custo medio e latencia media;
- validar que baixa confianca nao passa como sucesso automatico.

## Android

- `./gradlew testDebugUnitTest`.
- `./gradlew assembleDebug`.
- testes de persistencia local quando schema de historico mudar.
- QA manual das 5 telas principais.

## Legado

Testes antigos de parser, catalogo e motor local podem continuar rodando enquanto o codigo existir. Eles nao sao mais criterios de aceite do produto IA-first, exceto quando usados explicitamente como fallback.
