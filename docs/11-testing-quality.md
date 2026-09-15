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
- Testes de contrato e parser com fixtures locais quando necessario.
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

## Exportacao de Receita

- Comparar a imagem gerada por Canvas com o template HTML vertical original: cores, fonte, margens, colunas, divisorias, destaques e rodape.
- Receitas curtas mantem a folha vertical; receitas longas aumentam sua altura em uma unica imagem.
- Validar separadamente muitos ingredientes, preparo longo e ambos longos, incluindo textos extensos sem espacos e titulos de varias linhas.
- Validar preparo em linhas, em lista numerada, com bullets e em paragrafo unico; todos devem aparecer como etapas numeradas na imagem.
- Ultimo ingrediente, ultima etapa e rodape devem ficar inteiros, sem sobreposicao ou rolagem interna.
- Conferir que a imagem compartilhada permanece legivel apos envio em apps de mensagem, priorizando largura efetiva proxima de 2x do template quando houver memoria suficiente.
- Validar pt, en e es, grupos, ingredientes qualitativos, aproximacoes e receita sem preparo.
- Conteudo de receita deve ser tratado como texto puro no renderer; negrito explicito pode ser preservado como formatacao quando suportado.
- Validar o renderer no runtime Android, alem da JVM, para evitar diferencas de fonte, medicao e quebra de linha.
- Share envia somente um arquivo PNG, sem HTML, texto cru ou anexos por pagina.
- No dispositivo, conferir imagem completa, erro recuperavel e cancelamento ao sair da tela.

## Legado

Testes antigos de parser, catalogo e motor local foram removidos junto com o codigo legado. Novos testes devem nascer do contrato IA, dos validadores e dos ajustes locais pos-resposta.
