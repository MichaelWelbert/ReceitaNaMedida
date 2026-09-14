# Spec: Ingredient List Conversion

Status: Superseded

Substituida por `ai-recipe-interpretation.spec.md`. A adaptacao de receita vigente usa endpoint de IA e schema estruturado, nao parser/catalogo local como caminho principal.

## Objetivo

Converter uma lista inteira para a unidade escolhida usando o mesmo motor da conversao rapida.

"Receita inteira" e o nome conceitual para todos os ingredientes da lista. Nao significa processar a receita completa ou interpretar modo de preparo.

## Criterios de aceite

Para destino gramas:
- 500 g de polvilho doce permanece 500 g.
- 250 ml de leite integral usa a densidade cadastrada desse ingrediente; nao assumir 250 g.
- 1/2 copo de oleo usa capacidade do copo e densidade do ingrediente quando resolvidas.
- 1 colher (sopa) rasa de sal utiliza equivalencia compativel com a medida; nao descartar rasa.
- Colher rasa usa equivalencia nivelada; colher cheia usa equivalencia especifica ou segue aproximacao justificada/manter original.
- Referencia de rotulo com enchimento nao informado nao pode converter uma entrada explicitamente rasa, cheia, bem cheia ou compactada.
- Se a entrada nao informar enchimento e a unica referencia for de rotulo, o resultado so pode ser automatico quando a curadoria tiver aprovado aquele ingrediente/unidade como aproximacao.
- 1/2 xicara de farinha de trigo comum brasileira sem qualificador pode resultar em aprox. 50 g no MVP.
- 1 colher de sopa de polvilho doce ou azedo sem peso explicito permanece na medida original no MVP; demais ingredientes continuam convertendo.
- 4 colheres de sopa de acucar branco granulado sem qualificador resulta em aprox. 50 g no MVP.
- Colher sem indicacao de enchimento usa referencia nivelada e resultado em g marcado como aproximado.
- 1 ou 2 ovos permanece em unidades, sem pergunta de peso; com fator 2 resulta em 2 ou 4 ovos.
- 1 pacote de parmesao permanece 1 pacote; com fator 2 resulta em 2 pacotes, sem perguntar peso.
- 1 prato cheio (350 g) de queijo usa 350 g, sem somar prato e peso.
- Observacao quanto mais queijo, mais gostoso o pao vai ficar permanece intacta.
- Itens sem dados continuam originais e identificados; demais convertem.
- Ordem e ocorrencias repetidas permanecem.
- Titulo, porcoes e forma nao sao precondicoes.

## Modo gramas e ml e multiplicador

- Liquidos vao para ml; secos para g; ovos e embalagens mantem unidades.
- Fazer 2 dobra quantidades sem pedir rendimento.
- Aplicar fator antes de arredondar e preservar morno/aproximadamente.
- Validar quantidades da tabela da ADR-0025, com apresentacao conveniente atualizada pelas ADRs 0026 e 0027.
- Pacotes/ovos mantidos nao geram alerta de conversao incompleta.
- Com equivalencia de teste de 120 g por xicara, 2 a 3 xicaras de farinha resulta em 240 a 360 g; fator 2 resulta em 480 a 720 g, sem media ou escolha automatica de limite.
- Intervalo convertido preserva a indicacao de aproximacao quando aplicavel.
- 2 pacotes de 50 g de queijo ralado com fator 2 resulta em 4 pacotes de 50 g, sem pergunta, sem alterar peso por pacote e sem conversao automatica para gramas.
- 1 xicara + 2 colheres de sopa de leite resulta em 270 ml com capacidades 240 ml e 15 ml; fator 2 resulta em 540 ml, sem confirmacao quando os dados estao resolvidos.
- Sal a gosto e um fio de oleo permanecem como estao ao dobrar.
- 1 pitada de sal com fator 2 resulta em 2 pitadas de sal, sem conversao para g/ml nem confirmacao.
- Ao reduzir pela metade, 1 ovo resulta em 1/2 ovo, 3 ovos em 1 1/2 ovo e 1 pacote em 1/2 pacote.
- Fracoes de contagem nao geram confirmacao ou observacao de preparo e nao sao arredondadas para inteiro.

## Porcoes e unidades convenientes

- Serve 4, quero 8 aplica fator 2.
- Sem rendimento, oferecer 0,5x, 1x, 1,5x, 2x e 3x; nao exigir porcoes.
- Trocar de multiplicador para porcoes substitui o fator, sem acumular duas escalas.
- Rendimento original zero/invalido nao permite calcular por porcoes; multiplicador continua disponivel.
- No modo culinario, 2000 g de farinha aproximadamente pode aparecer como 2 kg de farinha aproximadamente.
- Valor interno permanece independente da unidade exibida.
- A tabela da ADR-0025 usa quantidades equivalentes; ADR-0026 atualiza a apresentacao conveniente.

## Casos adicionais aprovados

- 100 g em 2x e depois 3x resulta em 300 g.
- 0,04 g permanece positivo na exibicao; aumentar casas em vez de exibir zero.
- Automatico: 750 g permanece em g; 1500 g vira 1,5 kg; 2000 ml vira 2 l. Destino explicito prevalece.
- Serve 4 a 6 oferece multiplicador sem interromper.
- Rende 2 paes, quero 4 paes aplica fator 2 sem inferir pessoas.
- Entrada invalida em uma linha nao bloqueia as demais.

## Falhas locais

Texto vazio, linhas nao reconhecidas, densidade ou equivalencia ausente, unidade incompativel.
Falha por item nao descarta lista nem apresenta original como convertido.

## Dependencias

IngredientListParser, ConvertIngredientListUseCase, ConversionEngine e IngredientRepository.

## Prioridade

P0.
