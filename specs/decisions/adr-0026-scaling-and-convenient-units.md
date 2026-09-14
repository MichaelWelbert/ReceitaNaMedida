# ADR-0026: Porcoes, multiplicador e unidades convenientes

Status: Superseded

Substituida pela ADR-0032 para o contexto IA-first. Este documento permanece como historico do MVP local.

## Decisao

Oferecer duas maneiras alternativas de ajustar quantidades:
- Por porcoes, quando houver rendimento original: fator = porcoes desejadas / porcoes originais.
- Por multiplicador, mesmo sem rendimento: 0,5x, 1x, 1,5x, 2x e 3x.

Sem rendimento, apresentar a escolha Quanto voce quer fazer? com multiplicadores, sem exigir porcoes. Original 1x permite apenas converter. Rendimento pode ser informado ou reconhecido quando explicito; nao inferir pessoas a partir dos ingredientes.

Os modos sao alternativas para definir um unico fator. Trocar de modo substitui o fator anterior, sem multiplicar porcoes e multiplicador entre si. Recalcular a partir das quantidades originais corrigidas.

No modo culinario gramas e ml, permitir unidades metricas mais convenientes, como 2000 g exibidos como 2 kg. Preservar valor interno e qualificadores. Isso nao altera a unidade explicitamente solicitada na conversao rapida.

## Aceite

- Serve 4, quero 8: fator 2.
- Sem rendimento, selecionar 2x: fator 2, sem pendencia de porcoes.
- 1 kg de farinha aproximadamente com fator 2: 2 kg de farinha aproximadamente.
- Porcoes originais/desejadas devem ser positivas; dado invalido nao gera divisao nem impede escolher multiplicador.
- Rendimento ausente nao significa zero nem autoriza estimativa de pessoas.
- Unidade de exibicao nao modifica quantidade nem gera arredondamento intermediario.

## Pendencias delimitadas

Atualizacao: ADR-0027 resolve os comportamentos de kg/l, pequenas quantidades, rendimento em intervalo/unidades e exclusividade da forma abaixo. O texto seguinte e historico dessas pendencias.

Definir tabela de exibicao conveniente para valores fracionarios em kg/l e pequenos valores em g/ml; o exemplo 2000 g para 2 kg esta aprovado. Nao reduzir precisao apenas para encurtar o texto.
Definir reconhecimento de rendimentos em intervalos ou em unidades como paes; nao equiparar automaticamente unidades a pessoas.
Forma continua opcional e independente; combinacao com escala ainda precisa de regra.

## Relacao com decisoes anteriores

Complementa ADR-0025. Sua tabela continua referencia numerica, mas farinha pode aparecer em kg conforme esta decisao.
Nao amplia o parser para modo de preparo nem torna rendimento obrigatorio.
