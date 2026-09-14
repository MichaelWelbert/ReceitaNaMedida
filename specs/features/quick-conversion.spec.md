# Spec: Quick Conversion

Status: Superseded

Substituida por `ai-quick-conversion.spec.md`. A conversao rapida vigente usa entrada livre e o mesmo pipeline IA da receita adaptada. Este documento permanece como historico do motor local.

## Objetivo

Converter a medida de um ingrediente por vez, solicitando apenas dados necessarios. A identificacao do ingrediente nao e obrigatoria quando a conversao independe dele.

## Comportamento

Quantidade, origem e destino sao entradas explicitas. Ingrediente e condicional a massa/volume.
Nao interpretar receita ou exigir titulo, rendimento, secao ou preparo.

## Criterios de aceite

- 500 ml para l retorna 0,5 l sem ingrediente.
- 1 xicara com capacidade explicitamente definida como 240 ml retorna 240 ml sem ingrediente.
- Colher de sopa com capacidade definida para ml nao solicita ingrediente nem confirma novamente o tipo.
- Colher sem capacidade definida para ml solicita apenas o detalhe da unidade.
- Xicara para g solicita ingrediente e usa sua densidade.
- Colher/xicara para g com referencia de rotulo so retorna resultado automatico se a curadoria aprovou aquela referencia para entrada sem enchimento; entrada explicitamente rasa/cheia exige referencia compativel.
- 1/2 xicara de farinha de trigo comum brasileira para g retorna aprox. 50 g quando nao houver qualificador conflitante.
- 1 colher de sopa de polvilho doce para g nao retorna 20 g automaticamente no MVP.
- 1 colher de sopa de acucar branco granulado para g retorna aprox. 12,6 g no MVP.
- 350 F para C mantem aproximadamente 176,6667 internamente e exibe 177 C.
- Ingrediente desconhecido oferece aproximacao somente com referencia justificavel; sem referencia, permite manter original. Manter original nao e sucesso de conversao.
- Aproximacao identificada preserva entrada e utiliza criterio local especificado.
- Quantidade aceita fracoes e decimais; entrada invalida nao gera resultado.
- Idioma nao altera a capacidade de uma unidade selecionada.
- Resultado usa precisao interna separada da exibicao e preserva quantidade positiva pequena, como 0,04 g.
- Destino explicito e respeitado: se usuario escolhe g, 2000 g nao muda automaticamente para kg.

## Falhas

Quantidade invalida; unidade ausente ou incompativel; capacidade indefinida; densidade ausente/invalida.

## Dependencias

ConversionEngine, IngredientRepository e seed de unidades.

## Pendencias

Catalogo e perfis; criterio tecnico de aproximacao; limites numericos e precisao de implementacao. Comportamento de valores pequenos ja aprovado.

## Prioridade

P0.
