# ADR-0035: Reduzir o Escopo da IA ao Nucleo de Conversao

Status: Proposed - a parte de conversoes diretas foi substituida pela ADR-0037.

Data: 2026-09-16.

Relacionada a: [ADR-0031](adr-0031-ai-recipe-interpretation.md),
[ADR-0034](adr-0034-grounded-recipe-adaptation.md).

## Contexto

A ADR-0031 estabeleceu a IA como motor principal de interpretacao e conversao, no lugar do
parser local, do catalogo de ingredientes e do motor de conversao por regras. A ADR-0034
manteve todo o trabalho culinario numa unica chamada: limpar, organizar, traduzir e
converter.

**Esta proposta preserva a decisao central da ADR-0031.** A conversao de ingredientes
continua com a IA, porque e o que exige interpretacao culinaria e o que o parser por regras
nao deu conta. O que se discute aqui e a periferia: titulo, traducao e formatacao do
preparo.

A unica sobreposicao com o que a ADR-0034 descartou e a traducao por ferramenta separada.
A ADR-0037 adotou posteriormente calculos diretos de medidas no backend, mantendo fora
deste documento apenas a discussao sobre reduzir ainda mais a saida e o papel textual da IA.

O motivo para levantar o tema e novo: custo por chamada e uma cota diaria escassa. A
migracao para Cloud Functions expos os numeros. A saida estruturada responde por cerca de
80% do custo de cada adaptacao, cobrada a US$ 3,75 por milhao de tokens, e o modo de
preparo adaptado costuma ser o maior bloco dessa saida.

## Proposta

Reduzir o papel da IA ao que exige interpretacao culinaria: entender o ingrediente, a
quantidade e a unidade, e converter corretamente.

O restante migraria para o app:

- titulo definido pelo usuario, em vez de inferido pela IA;
- traducao do modo de preparo por ferramenta de traducao dedicada;
- formatacao do preparo pelo app;
- montagem final da receita inserindo os ingredientes convertidos na estrutura.

A expectativa e reduzir tokens de entrada e, principalmente, de saida.

## Condicoes Para Decidir

Esta proposta nao deve ser implementada por economia presumida. As condicoes:

1. A instrumentacao descrita em
   [2026-09-16-rate-limit-e-custo-ia-design.md](../../docs/superpowers/specs/2026-09-16-rate-limit-e-custo-ia-design.md)
   precisa ter produzido dados reais de uso, mostrando que fatia do custo vem do preparo
   adaptado.
2. O volume precisa ter crescido a ponto de a economia superar o custo de construir e
   manter as pecas novas.

Sem esses dados, a decisao seria baseada em estimativa, e o arranjo atual funciona.

## Problemas a Resolver Antes

### Medidas embutidas no modo de preparo

O preparo nao e texto neutro. Contem temperatura de forno, tempos e quantidades: "leve ao
forno a 180 C", "junte 1 xicara de leite". Uma ferramenta de traducao traduz as palavras e
preserva os numeros e unidades.

O resultado seria uma receita com ingredientes em gramas e Fahrenheit e um preparo falando
em xicaras e Celsius, na mesma tela. Hoje esse problema nao existe porque a IA adapta o
preparo ao mesmo destino dos ingredientes.

Qualquer implementacao precisa resolver isso antes, seja por pos-processamento das medidas
no texto traduzido, seja mantendo o preparo com a IA e tirando dela apenas o resto.

### Quem separa ingredientes do preparo

Para a IA converter apenas os ingredientes, alguem precisa primeiro separar, no texto
colado, o que e ingrediente e o que e passo de preparo — alem de ignorar anuncios,
historias e comentarios, e identificar grupos como massa, recheio e cobertura.

Isso e interpretacao, nao regra deterministica, e e o mesmo motivo que levou a ADR-0031 a
entregar a leitura da entrada a IA.

Se essa separacao for feita no app, a proposta troca custo de API por codigo fragil. Se
continuar na IA, o texto completo segue sendo enviado, e a economia vem apenas da saida
menor — que ainda e relevante, ja que a saida custa cinco vezes mais que a entrada.

A segunda leitura e a mais promissora: a IA continua lendo a receita inteira e devolve
menos.

### Titulo definido pelo usuario

Tecnicamente simples e economiza pouco, ja que o titulo e um campo curto. O custo real e
de experiencia: pedir que o usuario nomeie a receita acrescenta uma etapa a um fluxo cujo
valor e justamente ser rapido.

Vale medir se o titulo inferido incomoda alguem antes de trocar economia marginal por
atrito.

## Alternativas Consideradas

**Manter o arranjo atual.** E o que vale hoje. Funciona, tem fidelidade verificada e
nenhuma peca a manter alem do prompt.

**Reduzir apenas a saida.** Remover do schema o que o app nao usa, sem mudar o que a IA
faz. Ja em andamento com a remocao de `preparation.original_text`. Economia imediata, risco
nulo.

**Reduzir o escopo da IA.** Esta proposta. Maior economia potencial, maior risco e maior
custo de construcao.

**Trocar de modelo.** `gemini-2.5-flash` custa US$ 0,30 de entrada e US$ 2,50 de saida por
milhao, contra US$ 0,75 e US$ 3,75 do `3.6-flash`: cerca de 40% mais barato sem mudar uma
linha de arquitetura, apenas a lista de modelos configurada. Deve ser avaliado antes de
qualquer redesenho, porque o custo de tentar e um deploy de configuracao.

## Decisao

Nenhuma mudanca agora. Registrado como direcao a reavaliar quando as condicoes acima forem
atendidas.

A ordem de investigacao, do mais barato ao mais caro: trocar de modelo, reduzir a saida,
e so entao considerar redesenhar o fluxo.
