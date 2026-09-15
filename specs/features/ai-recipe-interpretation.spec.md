# Spec: AI Recipe Interpretation

Status: Implementado parcialmente

Implementado para entrada textual, endpoint controlado, schema v1, validacao local, UI de resultado, compartilhamento, salvamento e escala basica. Permanecem pendentes avaliacao ampla com corpus real, comparacao de modelos e endurecimento operacional do backend.

## Objetivo

Adaptar uma receita a partir de entrada livre usando endpoint de IA e resposta estruturada validada localmente.

## Entrada

- Texto colado ou digitado.
- Receita completa com ingredientes misturados no preparo.
- Lista de ingredientes limpa ou baguncada.
- Destino estruturado com perfil regional, preferencias condicionais do usuario e idioma de saida.

Foto, screenshot e PDF usam o mesmo contrato no futuro, mas nao sao criterio da primeira entrega textual.

## Comportamento Esperado

- App envia entrada bruta, tipo de entrada e destino estruturado para `RecipeAiClient`.
- Destino padrao vem das preferencias configuradas pelo usuario no inicio.
- Tela de receita mostra a preferencia aplicada ja selecionada, sem exigir nova escolha.
- Ao tocar na preferencia aplicada, usuario pode trocar o tipo de adaptacao apenas para aquela receita.
- Alternativas de adaptacao devem explicar claramente o efeito de cada escolha.
- Cliente real chama endpoint controlado; testes de contrato usam fixtures locais quando necessario.
- Resposta precisa conter schema versionado.
- App valida a resposta antes de exibir.
- Ingredientes sao exibidos por grupos quando existirem.
- Texto original de cada item e preservado.
- Aproximacoes sao marcadas.
- Quando nao houver base suficiente para converter, a medida original e preservada.
- Modo de preparo original e preservado.
- Modo de preparo adaptado so e exibido quando retornado de forma valida.
- Temperatura e tamanho de forma sao adaptados conforme destino quando houver confianca.
- Preferencias explicitas do usuario prevalecem sobre defaults do perfil.
- Usuario pode alterar o destino apenas para uma receita sem mudar a ideia do contrato.
- Depois de uma resposta validada, multiplicadores locais 0,5x, 1x, 1,5x e 2x ajustam quantidades estruturadas sem nova chamada IA.
- Multiplicador local parte sempre da resposta original da IA, nao do valor ja multiplicado na tela.
- Itens qualitativos ou sem quantidade convertida permanecem preservados.

## Criterios de Aceite

- Receita com massa e cobertura aparece em grupos separados.
- Preferencia da cozinha aparece pre-selecionada no fluxo de receita.
- Lista de alternativas so aparece quando o usuario decide alterar a preferencia daquela receita.
- Receita em cups/tbsp/F/inches pode ser adaptada para g/ml/C/cm.
- Receita com perfil EUA e override de secos para gramas mantem temperatura em Fahrenheit quando configurado.
- Forno, tempo, temperatura e tamanho de forma nao viram ingredientes.
- `a gosto`, `quanto baste` e opcionais nao recebem quantidade inventada.
- Alternativas continuam como alternativas.
- Item aproximado aparece com indicacao visual de aproximacao.
- JSON invalido gera erro recuperavel.
- Campo obrigatorio ausente gera erro recuperavel.
- Quantidade negativa, infinita ou NaN e rejeitada.
- Multiplicador 0,5x, 1,5x e 2x funciona sobre a resposta estruturada sem nova chamada IA.
- Trocar de 2x para 1,5x recalcula a partir de 1x, sem acumular 3x.
- Alternativas convertidas tambem acompanham o multiplicador.
- Campo `approximate` e preservado depois da escala.
- Historico salva snapshot da receita apresentada.
- Compartilhar gera uma unica imagem PNG vertical via renderer Canvas local, usando `app/src/main/assets/recipe-share/recipe-template.html` como referencia visual, com a marca localizada do app e envio pelo share nativo sem texto adicional.
- O renderer local usa a fonte Poppins e replica a estrutura do template: ingredientes em uma coluna a esquerda, preparo numerado a direita, medidas destacadas, nomes e medidas originais em linhas separadas, tags de aproximacao e rodape de marca.
- O preparo compartilhado aparece em etapas numeradas. Quando a IA devolver o preparo em um unico paragrafo, o renderer separa marcadores numerados, bullets e frases em passos legiveis.
- A largura e a composicao do template permanecem estaveis. A altura cresce conforme a maior coluna, inclusive para nomes, titulos e etapas longas, sem limite de linhas, cortes ou paginacao.
- O rodape permanece abaixo das duas colunas. A geracao nao depende de WebView, rede, tema ou tamanho de fonte do dispositivo.
- A imagem deve ser gerada em alta resolucao para permanecer legivel em apps de mensagem. Em aparelhos com menos memoria, a resolucao da imagem inteira pode ser ajustada proporcionalmente, preservando todo o conteudo e a formatacao.
- Geracao desabilita novos toques em compartilhar ate concluir e informa falha recuperavel no idioma do app.

## Falhas

- Endpoint indisponivel.
- Timeout.
- Resposta fora do schema.
- Modelo retorna texto em vez de JSON.
- Entrada sem conteudo culinario reconhecivel.

## Dependencias

- `RecipeAiClient`.
- Modelos Kotlin do schema IA.
- `StructuredRecipeValidator`.
- `AdaptRecipeUseCase`.
- Fixtures JSON.

## Prioridade

P0.
