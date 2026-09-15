# Testes e Qualidade

Status: rebaselined para arquitetura IA-first.

## Contrato IA

- Parse de fixtures JSON validas.
- Rejeicao de JSON invalido.
- Rejeicao de campos obrigatorios ausentes.
- Rejeicao de quantidades negativas, infinitas ou NaN.
- Preservacao de `original_text`.
- Aproximacoes marcadas no item.
- Alternativas e opcionais preservados.
- Preparo original preservado.
- Preparo adaptado aceito somente quando presente e valido.

## Dominio Local

- Multiplicador aplicado sobre valores estruturados originais.
- Rendimento conhecido substitui multiplicador, sem acumular fator.
- Conversoes metricas simples g/kg e ml/L.
- Itens qualitativos ou sem quantidade permanecem preservados.
- Itens qualitativos ou preservados nao ganham quantidade inventada.

## ViewModels

- Estados loading, sucesso e erro.
- Fake de `RecipeAiClient` para testes sem rede.
- Falha de endpoint nao apaga entrada.
- Rascunho restaura entrada e destino.
- Historico salva snapshot apresentado.

## Backend e Modelo

Antes de liberar IA real:

- testar pelo menos 100 entradas reais;
- comparar pelo menos 2 modelos com mesmo schema e prompt;
- medir extracao correta, agrupamento, unidade, conversao, preparo e aproximacao;
- registrar custo medio e latencia media;
- validar que incerteza culinaria nao aparece como valor exato silencioso.

## Android

- `./gradlew testDebugUnitTest`.
- `./gradlew assembleDebug`.
- testes de persistencia local quando schema de historico mudar.
- QA manual das 5 telas principais.

## Legado

Testes antigos de parser, catalogo e motor local foram removidos junto com o codigo legado. Novos testes devem nascer do contrato IA, dos validadores e dos ajustes locais pos-resposta.
