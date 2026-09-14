# Edge Cases Revisados

Status: Superseded para o MVP IA-first.

Este documento permanece como historico do motor local. Edge cases vigentes para produto IA-first devem ser descritos em torno de schema, confidence, revisao pontual, validacao de resposta e ajustes locais posteriores.

## Base e status

O produto facilita medir ingredientes com utensilios disponiveis. Conversao rapida trata um ingrediente; receita inteira trata a lista, preparo, temperatura e forma quando houver confianca. Perfis e preferencias de destino substituem o antigo modo fixo de gramas e ml. Multiplicador nao exige rendimento. Forma e opcional.

Consolidado significa comportamento ja confirmado. Proposta significa solucao recomendada, ainda nao aprovada. Prioridades abaixo sao de especificacao: P0 antes do motor/lista, P1 antes de finalizar experiencia, F apenas para adaptacao por forma.
Este documento substitui o levantamento disperso de edge cases, sem reativar ADRs historicas integralmente.

## Comportamentos consolidados

| ID | Caso | Solucao vigente | Aceite |
| --- | --- | --- | --- |
| EC-01 | Ovos, pacotes, latas e potes | Manter unidade pratica, sem pedir peso ou emitir alerta; multiplicar quantidade quando solicitado. | 2 ovos e 1 pacote, fator 2: 4 ovos e 2 pacotes. |
| EC-02 | Liquidos em xicara no modo g/ml | Converter volume para ml, sem densidade; capacidade da xicara precisa estar definida. | 1/2 xicara de oleo com xicara 240 ml: 120 ml. |
| EC-03 | Seco em colher/xicara | Usar equivalencia do ingrediente para g; tipo de unidade ja explicito nao exige nova pergunta. | Colher de sopa de acucar depende de equivalencia, nao so do volume da colher. |
| EC-04 | Item ja na unidade desejada | Preservar valor na conversao; multiplicar se solicitado. | 10 g de fermento: 10 g; fator 2: 20 g. |
| EC-05 | Falta titulo, rendimento ou tamanho de forma | Nao perguntar para conversao ou multiplicador. | Fazer 2 funciona apenas com a lista. |
| EC-06 | Texto livre, observacoes e ingredientes repetidos | Preservar ordem, ocorrencias e texto original; nao converter observacao em ingrediente. | Morno, aproximadamente e opcional continuam associados ao item. |
| EC-07 | Peso equivalente explicito | Usar peso da mesma quantidade, sem somar duas medidas. | 1 prato cheio (350 g) de queijo: 350 g. |
| EC-08 | Alternativas de contagem | Preservar alternativas e aplicar fator a cada uma. | 1 ou 2 ovos, fator 2: 2 ou 4 ovos. |
| EC-09 | Item nao reconhecido ou sem conversao | Manter item e permitir correcao pontual; outros itens continuam. | Nenhuma linha desaparece do resultado. |
| EC-10 | Forma ausente | Forma so e solicitada ao escolher adaptar para outra forma. | Converter/dobrar nao mostra pendencia de forma. |

## Casos detalhados

### EC-11: Copo, colher ou xicara sem capacidade definida

Prioridade: P0. Aprovado: solicitar capacidade quando necessaria e permitir manter original sem bloquear outros itens. Aplicacao em lote abaixo ainda e proposta.
Exemplo: 1/2 copo de oleo. Solicitar capacidade apenas se necessario para converter. Se unidade/perfil ja estiver selecionado, reutilizar. Sem informacao, manter medida original e converter os outros itens.
Proposta: permitir aplicar a escolha a ocorrencias iguais na lista, com escopo visivel, sem alterar preferencias globais silenciosamente.
Aceite: escolher copo 200 ml produz 100 ml para meio copo; nao presumir que todo copo tem essa capacidade.

### EC-12: Ingrediente desconhecido e aproximacao

Prioridade: P0. Regra aprovada; catalogo e criterio tecnico pendentes.
So importa para conversoes dependentes do ingrediente. Oferecer aproximacao apenas quando houver categoria/ingrediente semelhante sustentado pelo catalogo, apresentar a referencia usada e marcar aprox. Sem base, manter original e permitir correcao; nao atribuir densidade arbitraria. Os demais itens continuam convertendo.
Aceite: ingrediente desconhecido em 100 g para g nao bloqueia; em xicara para g nao recebe densidade de agua automaticamente.
Pendencia: catalogo de categorias, fontes e criterio de confianca. Aprovacao anterior de aproximacao nao equivale a aprovar qualquer estimativa.

### EC-13: Nome ambiguo ou digitado errado

Prioridade: P0. Busca tolerante consolidada e principio de automacao confirmado.
Aliases seguros resolvem automaticamente; poucas opcoes somente se ambiguidade relevante persistir. Nao interromper por erro de grafia irrelevante ao calculo.
Aceite: nome nao identificado nao impede g para kg; farinha ambigua em volume para massa permite selecionar o tipo.

### EC-14: Rasa, cheia, bem cheia ou compactada

Prioridade: P0. Regra aprovada para colher rasa, cheia e sem indicacao; primeiras decisoes de rotulo fechadas para MVP.
Rasa usa equivalencia nivelada. Cheia usa equivalencia especifica quando disponivel; sem ela, oferecer aproximacao identificada com referencia justificavel ou manter original. Nao aplicar fator universal a cheia.
Sem indicacao, usar colher nivelada como referencia e marcar conversao para gramas como aproximada, sem interromper o fluxo por esse motivo. Isso nao dispensa identificar tipo/capacidade da colher e ingrediente quando necessarios.
Referencia de rotulo com enchimento nao informado nao atende `rasa`, `cheia`, `bem cheia` ou `compactada`. Para entrada tambem sem enchimento, pode ser usada somente se a curadoria aprovar aquele ingrediente/unidade como aproximacao, com texto original preservado.
MVP: farinha de trigo comum brasileira pode converter `1/2 xicara` para aprox. 50 g quando nao houver qualificador; polvilho doce/azedo em colher de sopa por rotulo nao converte automaticamente.
Aceite: qualificador nunca e descartado silenciosamente. Bem cheia e compactada ainda precisam de equivalencias e detalhamento; nao estender automaticamente a regra de cheia.

### EC-15: Manteiga, mel, iogurte e outros destinos menos obvios

Prioridade: P0. Principio confirmado: escolher automaticamente com base no catalogo e perguntar apenas duvida real.
Modo gramas e ml usa destino culinario preferido por ingrediente: manteiga, mel e iogurte em g; leite, agua e oleo em ml. Correcao voluntaria permanece disponivel; catalogo completo ainda a definir.
Aceite: manteiga derretida continua identificada com seu estado e usa equivalencia compativel; tabela de destinos deve ter cobertura definida.

### EC-16: Meio ovo ou fracao de pacote ao reduzir

Prioridade: P0. Aprovado.
Preservar fracao, sem arredondar contagem para inteiro e sem converter automaticamente para peso. Exibir apenas a quantidade fracionaria, sem dica de preparo ou confirmacao.
Aceite: 3 ovos com fator 0,5: 1 1/2 ovo; 1 ovo: 1/2 ovo; 1 pacote: 1/2 pacote. Nao acrescentar observacao como bater o ovo e usar metade.

### EC-17: Pitada, fio e a gosto

Prioridade: P0. Aprovado.
Sal a gosto e um fio de oleo permanecem como estao. Pitadas com quantidade explicita acompanham o fator: 1 pitada vira 2 pitadas ao dobrar, sem conversao a g e sem pergunta. Isso substitui a antiga regra ampla que proibia escalar qualquer pitada.
Aceite: texto sem quantidade nao ganha numero; um fio permanece qualitativo; pitada nao recebe peso inventado.

### EC-18: Intervalo, alternativa ou soma

Prioridade: P0. Soma, intervalo e preservacao de alternativas aprovados.
Distinguir 1 a 2 xicaras (intervalo), 1 ou 2 ovos (alternativas) e 1 xicara + 2 colheres (soma). Escalar todos os valores relevantes; nao substituir por media.
Aceite: fator 2 em intervalo 1 a 2 produz 2 a 4; somas so se consolidam com unidades e ingrediente resolvidos. Caso incerto preserva original para correcao.

Intervalo aprovado: converter ambos os limites sem escolher valor ou media. Com equivalencia de exemplo de 120 g por xicara, 2 a 3 xicaras de farinha resulta em 240 a 360 g; fator 2 resulta em 480 a 720 g. Preservar indicacao de aproximacao quando aplicavel. A equivalencia do exemplo nao define um valor universal para farinhas.

Soma aprovada: converter cada parcela da mesma quantidade de ingrediente e somar automaticamente. 1 xicara + 2 colheres de sopa de leite, com capacidades 240 ml e 15 ml, resulta em 270 ml; fator 2 resulta em 540 ml. Solicitar apenas dados ausentes que impeçam o calculo, preservando o original.

### EC-19: Parentese e embalagem com peso

Prioridade: P0. Aprovado para peso por embalagem e multiplicacao.
Distinguir equivalencia total de conteudo por embalagem. 2 pacotes de 50 g significa 50 g por pacote, nao total; pacote continua pacote no modo misto.
Multiplicar apenas o numero de pacotes, sem perguntas nem conversao automatica para gramas.
Aceite: ao dobrar, 4 pacotes de 50 g, nao 4 pacotes de 100 g. 1 prato (350 g) com fator 2 representa 700 g. Comentarios entre parenteses nao sao pesos.

### EC-20: Numeros locais e entrada invalida

Prioridade: P0. Aprovado.
Aceitar 1 e 1/2, 1 1/2, 1/2 e fracoes Unicode. Valores ambiguos como 1.000 seguem contexto de idioma/formatacao e vao para correcao se inconclusivos; nao tentar adivinhar silenciosamente.
Rejeitar denominador zero e valores nao finitos. Quantidades de ingrediente negativas e multiplicador zero/negativo geram erro local. Temperatura negativa continua valida no conversor de temperatura.
Aceite: erro de uma linha nao derruba a lista; limites superiores do multiplicador e quantidade ainda precisam de definicao.

### EC-21: Arredondamento apaga quantidade pequena

Prioridade: P0. Aprovado.
Manter precisao interna e aumentar casas na exibicao quando arredondamento padrao apagaria quantidade positiva. Nao transformar 0,04 g em 0 g.
Aceite: multiplicar antes de arredondar; 50,4 g com fator 2 vira 100,8 g e pode exibir aprox. 101 g. Limite de casas e limiar de medida pratica precisam ser definidos.

### EC-22: Alterar destino ou multiplicador novamente

Prioridade: P0. Aprovado.
Recalcular sempre da entrada original corrigida e do fator atual, nao do resultado anterior.
Aceite: 100 g, fazer 2 e depois fazer 3 resulta em 300 g, nao 600 g. Correcoes por item persistem e perguntas resolvidas nao reaparecem sem motivo.

### EC-23: Texto misturado e interrupcao do app

Prioridade: P1. Aprovado.
Linhas de preparo acidentais sao mantidas como texto, sem escalar tempo/temperatura. Nenhum titulo e obrigatorio.
Salvar automaticamente e restaurar rascunho e ajustes apos interrupcao, separado de biblioteca de receitas. Politica de retencao ainda pendente.
Aceite: revisao ou retorno ao fluxo nao perde o texto digitado; contrato de rascunho em specs/features/draft-recovery.spec.md.

## Forma: somente quando acionada

### EC-24: Original desconhecida ou medidas incompletas

Prioridade: F. Aprovado.
Sem medidas originais nao calcular fator de forma. Permitir informar depois ou seguir sem esse ajuste; conversao/multiplicador continuam.
Validar dimensoes positivas, unidade e formato antes do calculo.

### EC-25: Profundidade diferente, furo ou formato irregular

Prioridade: F. Aprovado.
Area so e uma aproximacao para formas comparaveis, buscando mesma altura de massa. Informar a premissa; nao prometer equivalencia para profundidades diferentes ou forma com furo usando circulo cheio.
Suportar inicialmente apenas retangular/quadrada e redonda sem furo; outros casos mantem ajuste manual. Inclusao da funcionalidade no MVP ainda nao fechada.

### EC-26: Forma e multiplicador aplicados juntos

Prioridade: F. Aprovado.
Nao multiplicar fatores silenciosamente: fazer 2 pode significar duas formas originais ou mais massa para uma forma maior.
Escolher entre escala de quantidade e ajuste por forma na mesma adaptacao, sem acumular fatores.
Aceite: nenhuma dupla escala acidental. A formula antiga servingFactor * panFactor nao e regra ativa.

## Ordem de fechamento

Atualizacao aprovada (ADR-0026): escala por porcoes quando houver rendimento ou por multiplicador sem rendimento, usando um unico fator. Apresentacao conveniente inclui 2000 g como 2 kg.

EC-27 aprovado: serve 4 a 6 oferece multiplicador; rende 2 paes permite ajustar para 4 paes, sem inferir pessoas.
EC-28 aprovado: no modo automatico usar g/ml abaixo de 1000 e kg/l a partir de 1000; preservar precisao e respeitar unidade explicita.
ADR-0027 registra a aprovacao conjunta de EC-20 a EC-28.

1. Unidades/capacidades, catalogo, aproximacao e destinos g/ml (EC-11 a EC-15).
2. Multiplicacao e reconhecimento de quantidades (EC-16 a EC-20).
3. Precisao, recalculo e recuperacao (EC-21 a EC-23).
4. Forma, separadamente e sem bloquear o conversor (EC-24 a EC-26).

O usuario pode aprovar ou ajustar propostas individualmente. Sugestoes residuais nao apresentadas continuam propostas; nenhuma implementacao iniciada.
