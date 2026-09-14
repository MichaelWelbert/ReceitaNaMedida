# Regras de Negocio

Regras vigentes conforme ADRs 0024 a 0030 e aprovacoes em docs/12-edge-cases.md. Plano de telas vigente: references/plano_conceitual_telas_conversor_culinario_v3.html.

## RN-001 Grandezas e unidades

Massa, volume e temperatura fazem parte do MVP. Unidade tem identidade independente do texto traduzido. Colher e xicara precisam de capacidade definida para conversoes de volume.

## RN-002 Conversao direta

Dentro da mesma grandeza, ingrediente nao e necessario. Exemplos: g/kg, ml/l e colher de sopa/ml com perfil definido.

## RN-003 Densidade

Massa/volume exige densidade do ingrediente: massa = volume * densidade; volume = massa / densidade. Densidade deve ser positiva, ter fonte e unidade g/ml.

## RN-004 Ingrediente desconhecido

Quando densidade for necessaria, oferecer usar aproximacao somente com referencia semelhante justificavel no catalogo, informando a referencia utilizada. Sem essa base, manter original e permitir correcao; demais itens continuam convertendo.
A aproximacao deve ser marcada aprox. e preservar entrada. Nao assumir densidade de agua para qualquer ingrediente.
Categorias e criterios de selecao permanecem pendentes; nao implementar escolha arbitraria.

## RN-005 Temperatura

Converter Celsius/Fahrenheit sem ingrediente. Conversao inclui deslocamento, nao apenas fator multiplicativo.
Nao interpretar tempo ou instrucoes de forno.

## RN-006 Informacao condicional

Pedir apenas informacao ausente que afete a conversao.
Colher para ml exige tipo/capacidade, mas dispensa ingrediente.
Colher para g exige tipo/capacidade e densidade.
Unidade selecionada explicitamente nao precisa de nova confirmacao.

Colher rasa usa equivalencia de colher nivelada. Colher cheia usa equivalencia especifica; sem ela, oferecer aproximacao identificada com base justificavel ou manter original, sem fator universal.
Referencia de rotulo com medida caseira declarada, como `20 g (1 colher de sopa)`, nao equivale automaticamente a colher rasa ou cheia. Ela pode ser usada como evidencia de mercado; para conversao automatica no MVP, precisa de decisao editorial por ingrediente/unidade e deve aparecer como aproximada quando a entrada nao informa enchimento.
Colher sem indicacao de enchimento usa nivelada como referencia e marca a conversao para gramas como aproximada, sem pedir confirmacao do enchimento. Tipo/capacidade e ingrediente continuam necessarios quando afetarem o calculo.

Decisao MVP para rotulos: farinha de trigo comum brasileira pode usar `1/2 xicara ~= 50 g` como aproximacao quando a entrada nao informa enchimento nem subtipo conflitante. Polvilho doce e polvilho azedo nao usam automaticamente `1 colher de sopa = 20 g`; preservar a medida original se nao houver peso explicito.

Para 1/2 copo de oleo no modo gramas e ml, solicitar capacidade do copo se ausente. Com copo de 200 ml, resultado e 100 ml. Se o usuario nao souber, permitir manter 1/2 copo de oleo e converter os demais itens; nao assumir capacidade padrao.

## RN-007 Idioma e perfil

Portugues, ingles e espanhol no MVP. Idioma nao determina capacidade de unidades regionais.
Usar perfil/unidade selecionados; nao inferir perfil de uma receita.
Catalogo inicial de perfis e capacidades precisa ser validado antes da implementacao.

## RN-008 Busca de ingrediente

Aliases canonicos, normalizacao de acentos, caixa, espacos, pontuacao leve e plural simples.
Erros pequenos podem gerar sugestoes. Baixa confianca ou ambiguidade exige selecao.
Essa busca so condiciona conversoes que precisam do ingrediente.

## RN-009 Quantidades

Campo numerico aceita 1/2, 1 1/2, 1,5, 1.5 e fracoes Unicode usuais.
A normalizacao numerica tambem e usada nas quantidades extraidas das linhas de ingredientes.
Entrada invalida nao produz resultado numerico.

## RN-010 Precisao

Manter valor interno independente da exibicao e nao recalcular a partir do texto arredondado.
Regra base: g/ml abaixo de 10 ate uma casa decimal; a partir de 10 inteiro; temperatura inteira; colheres podem usar fracoes culinarias.
Aumentar casas decimais quando necessario para nao apagar quantidade positiva: 0,04 g nao vira 0 g. Limites numericos e tolerancia das fracoes continuam pendentes.

## RN-011 Equivalencias especiais

Lata, pacote e contagem nao possuem equivalencia universal para g/ml. Sem equivalencia especifica, nao converter.
No fluxo de lista, preservar ovos, pacotes, latas e potes nas unidades originais, sem pedir peso automaticamente. Isso e resultado esperado, nao pendencia ou falha. Multiplicador altera sua quantidade sem mudar a unidade.

Peso informado por embalagem permanece constante: 2 pacotes de 50 g de queijo ralado com fator 2 resulta em 4 pacotes de 50 g. Nao multiplicar o peso por pacote nem converter automaticamente o item para peso total.

## RN-012 Resultado

Distinguir convertido, aproximado e nao convertido. Preservar quantidade e unidades de entrada no historico.
Na lista, preservar cada linha, sua ordem e observacoes; nao exigir titulo, porcoes, formas ou modo de preparo.

## RN-013 Conversao em lista

Reconhecer quantidade, unidade e ingrediente, sem obrigar o usuario a reconstruir a receita em formulario. Aplicar unidade de destino por item. Quantidades ja nessa unidade permanecem iguais.

## RN-014 Equivalencia explicita e alternativas

Medidas explicitamente somadas para o mesmo ingrediente sao convertidas para unidade comum e somadas automaticamente. Com xicara de 240 ml e colher de sopa de 15 ml, 1 xicara + 2 colheres de sopa de leite resulta em 270 ml; fator 2 resulta em 540 ml. Pedir apenas dados ausentes necessarios ao calculo. Preservar original e distinguir soma de equivalencia e alternativa.

Um peso explicito da mesma quantidade, como 1 prato cheio (350 g), tem prioridade para destino gramas e nao deve ser somado nem duplicado.
Preservar 1 ou 2 ovos em unidades, sem escolher uma alternativa nem transformar em media. Ao dobrar, exibir 2 ou 4 ovos.

Intervalos de quantidade convertem e escalam ambos os limites, sem escolher um valor ou calcular media. Com equivalencia de 120 g por xicara, 2 a 3 xicaras resulta em 240 a 360 g; fator 2 resulta em 480 a 720 g. Preservar aproximacao quando aplicavel e calcular antes do arredondamento.

## RN-015 Preservacao e revisao

Preservar original, qualificadores (rasa, cheio), opcionais, alternativas de ingrediente e observacoes. Nao converter palavras a gosto/quanto baste em valores inventados.
Cada ocorrencia permanece separada, inclusive ingredientes repetidos. Preservar secoes presentes sem exigir ou inventar secoes.
Dado ausente gera pendencia apenas no item afetado. Usuario pode corrigir ou manter original, enquanto os demais convertem.
Nao tratar todo texto entre parenteses como equivalencia: pode ser observacao.

## RN-016 Modo gramas e ml

Adaptar liquidos para ml e ingredientes secos para g. Leite, agua e oleo ja medidos em volume nao precisam de densidade para esse destino.
Ovos e embalagens permanecem em suas unidades praticas, sem aviso de falha.
Conversao de colheres de acucar/sal para g usa equivalencia do ingrediente e da medida.
MVP: 1 colher de sopa de acucar branco granulado sem qualificador usa derivacao aprovada de 3 colheres de cha e resulta em aprox. 12,6 g. Isso nao autoriza derivar unidades para outros ingredientes sem decisao especifica.
Quando o catalogo so tiver referencia de rotulo para uma medida sem enchimento, nao usar esse valor para uma entrada explicitamente `rasa`, `cheia`, `bem cheia` ou `compactada`. Se a entrada tambem nao informar enchimento e houver fontes convergentes aprovadas, o app pode converter com `aprox.` e preservar o original.
Destino culinario deve ser escolhido automaticamente pelo catalogo: manteiga, mel e iogurte em g; leite, agua e oleo em ml. Perguntar apenas se ambiguidade relevante persistir. Demais ingredientes exigem detalhamento do catalogo, nao confirmacao sistematica do usuario.

## RN-017 Multiplicador

Fazer 2 significa duas vezes a lista original, nao duas porcoes. Nao exigir rendimento.
Multiplicar quantidades, inclusive ovos e pacotes, preservando qualificadores como morno e aproximadamente.
Aplicar fator sobre valor interno, antes do arredondamento. Itens qualitativos sem quantidade permanecem sem escala.

Sal a gosto e um fio de oleo permanecem como estao. Pitadas com quantidade explicita acompanham o fator: 1 pitada de sal com fator 2 resulta em 2 pitadas, sem converter para g/ml e sem confirmacao.

Contagem e embalagens podem resultar em fracoes: 1 ovo com fator 0,5 vira 1/2 ovo; 3 ovos viram 1 1/2 ovo. Exibir a fracao sem arredondar para inteiro, perguntar ou acrescentar dica de preparo.

Multiplicadores previstos: 0,5x, 1x, 1,5x, 2x e 3x. Sem rendimento, oferecer Quanto voce quer fazer?, sem exigir porcoes.

## RN-017A Porcoes

Com rendimento conhecido, permitir fator = rendimento desejado / rendimento original, com valores positivos e mesma unidade (porcoes, paes etc.). Nao inferir rendimento dos ingredientes.
Porcoes e multiplicador sao modos alternativos: usar apenas um fator e recalcular da entrada original corrigida. 100 g ajustados para 2x e depois 3x resultam em 300 g.
Serve 4 a 6 oferece multiplicador sem interromper. Rende 2 paes permite ajustar para 4 paes, sem inferir pessoas.

## RN-017B Unidade conveniente

No modo culinario gramas e ml, apresentar unidades metricas convenientes: 2000 g podem ser exibidos como 2 kg. Manter valor interno e qualificadores; nao recalcular pelo texto exibido.
Conversao rapida para unidade explicitamente escolhida respeita esse destino.
No modo automatico usar g/ml abaixo de 1000 e kg/l a partir de 1000. Escolher unidade pelo valor interno antes de arredondar, preservando precisao. Destino explicito tem prioridade.

## RN-018 Forma opcional

Solicitar forma original e desejada apenas se o usuario escolher adaptar por forma.
Sem referencia original, nao calcular esse fator. Conversao e multiplicador continuam disponiveis.
A ausencia de forma na receita nunca e uma pendencia geral.
Suportar inicialmente formas redondas sem furo e retangulares/quadradas comparaveis, assumindo mesma altura de massa e informando a premissa. Nao aplicar automaticamente a formas irregulares, com furo ou profundidades incompativeis.
Escala de quantidade e forma sao modos alternativos; nunca acumular fatores. Ver ADR-0027.
