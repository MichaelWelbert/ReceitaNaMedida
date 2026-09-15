# Spec: Ingredient List Review

Status: Superseded

Substituida pela arquitetura IA-first vigente: incerteza culinaria normal aparece como aproximacao ou preservacao da medida original, sem fluxo obrigatorio de revisao contextual. Este documento permanece como historico do fluxo local antigo.

## Objetivo

Corrigir somente o que afeta a conversao desejada ou foi reconhecido incorretamente.

## Criterios de aceite

- Unidade ja explicita nao exige nova confirmacao.
- Colher de sopa sem indicacao de enchimento usa referencia nivelada e marca conversao para g como aproximada, sem pergunta sobre enchimento.
- Colher cheia sem equivalencia especifica permite aproximacao identificada com referencia justificavel ou manter original; nao presume fator universal.
- Rotulo nutricional que declara `1 colher` sem dizer rasa/cheia aparece como evidencia de catalogo, nao como resposta para uma linha que diz `colher rasa`, `colher cheia`, `bem cheia` ou `compactada`.
- Resultado aproximado baseado em rotulo deve manter o texto original e indicar aproximacao; se a curadoria nao aprovou aquela aproximacao, a linha fica preservada e os demais itens seguem convertendo.
- Farinha de trigo comum brasileira em xicara, sem qualificador, fica resolvida como aproximacao MVP.
- Polvilho doce/azedo em colher de sopa fica preservado quando nao houver peso explicito, sem perguntar rasa/cheia como se isso resolvesse a falta de referencia.
- Acucar branco granulado em colher de sopa sem qualificador fica resolvido como aproximacao MVP por derivacao aprovada.
- 250 ml para g usa o ingrediente reconhecido; so pede selecao se identidade/densidade estiver pendente.
- Copo para g solicita capacidade quando ausente.
- 1/2 copo de oleo para ml solicita capacidade apenas quando ausente; copo de 200 ml resulta em 100 ml.
- Se o usuario nao souber a capacidade, pode manter a medida original; os demais ingredientes continuam convertendo.
- Pacotes e ovos permanecem em suas unidades ao adaptar a lista; nao pedir peso nem marcar pendencia.
- No modo gramas e ml, leite/agua/oleo em unidades de volume convertem para ml sem pedir densidade.
- Prato cheio (350 g) para g nao pergunta capacidade do prato.
- Item pendente permite manter original; demais itens continuam.
- Usuario pode corrigir quantidade, unidade e ingrediente reconhecidos.
- Original permanece acessivel apos correcao.

## Dependencias

Estado por item, IngredientRepository e conversao selecionada.

## Prioridade

P0.
