# Feedback dos Limites na Interface

Status: Aprovado, nao implementado.

Data: 2026-09-17.

Relacionado: [limite de uso e custo](2026-09-16-rate-limit-e-custo-ia-design.md).

## Problema

Os limites existem e funcionam, mas o usuario so os descobre ao ser recusado. Ele cola uma
receita de 12 mil caracteres, aperta o botao, espera, e recebe um erro. Ou adapta a decima
receita do dia sem saber que era a ultima.

Nos dois casos a informacao existia antes da acao e nao foi mostrada.

## Objetivo

Dar ao usuario o sinal antes da acao, sem transformar os limites em elemento permanente da
interface. Quem nao e afetado por um limite nao deve ve-lo.

Fora de escopo: mudar qualquer limite, mudar a validacao do servidor, ou consultar saldo
sem adaptar.

## Contador de Caracteres

Entra na `Row` que ja abriga Colar e Limpar, alinhado a direita, abaixo do campo de texto.

Permanece invisivel ate 75% do limite e entao aparece, no formato `6.120 / 8.000`. Ao
ultrapassar, muda para a cor de erro.

O gatilho de 75% e derivado do limite, nao um numero proprio: mudar o limite move o ponto
de aparicao junto. Uma receita comum tem entre mil e tres mil caracteres, entao na pratica
o contador nunca aparece para a maioria.

`MAX_INPUT_CHARS` hoje e constante privada do `RecipeAiViewModel`. O estado da tela passa a
expor o tamanho atual da entrada e o limite, e a tela apenas formata o que recebe. O numero
continua tendo uma unica fonte.

## Botao de Adaptar

Fica desabilitado em duas situacoes: campo vazio, e entrada acima do limite.

Um botao desabilitado sem explicacao ao lado e pior que um botao que falha, entao o
bloqueio por tamanho **exige** que o aviso esteja visivel: contador em cor de erro mais a
mensagem de receita longa demais abaixo do campo. As duas coisas aparecem juntas ou nenhuma
aparece.

Com o botao desabilitado no campo vazio, o erro `EmptyRecipeInput` deixa de ser alcancavel
pela tela. Ele permanece no `RecipeAiViewModel` como defesa: a validacao nao pode depender
da interface, e o metodo continua chamavel de outros pontos. Passa a ser exercitado apenas
por teste, e isso e deliberado, nao descuido.

## Saldo Diario

A Function passa a informar quantas adaptacoes restam a instalacao no dia. O envelope de
resposta vira `{ payload, remaining }`.

Isso e aditivo: o contrato `recipe-ai-v1` dentro de `payload` nao muda, e um cliente antigo
que ignore o campo continua funcionando.

`remaining` e o saldo do usuario, nunca o do app. O teto global nao e exposto ao cliente:
dizer a alguem que o aplicativo tem 900 adaptacoes por dia nao o ajuda em nada e revela
operacao.

Quando o contador nao pode ser lido — Firestore indisponivel, o caso em que a adaptacao
passa sem contar — `remaining` vem nulo e a interface nao mostra nada.

O app guarda o valor recebido e exibe um aviso discreto quando ele for **2 ou menos**,
junto ao resultado da adaptacao que acabou de acontecer. E o momento em que o numero mudou
e o usuario esta olhando.

### Limitacao aceita

O app so conhece o saldo depois da primeira adaptacao do dia. Quem abrir o aplicativo tendo
usado nove na noite anterior nao vera aviso ate adaptar uma vez.

Resolver isso exigiria uma chamada de consulta ao abrir o app — gastar recurso para avisar
sobre economia de recurso, em toda abertura, para o beneficio raro de avisar antes da
primeira adaptacao. Nao compensa.

## Mensagens

Duas strings novas nos quatro idiomas ja suportados (`values`, `values-en`, `values-es`,
`values-pt`):

| Uso | Conteudo |
| --- | --- |
| Contador | `%1$d / %2$d`, sem palavras |
| Saldo baixo | Informa quantas restam e que o limite e diario |

A mensagem de receita longa demais ja existe (`error_input_too_long`) e e reutilizada.

Nenhum numero de limite fica fixo em `strings.xml`: os valores chegam por parametro, porque
o limite por instalacao muda em tempo de execucao pelo Remote Config.

## Testes

No servidor, `handleAdaptRecipe` passa a devolver `remaining` e o limitador passa a informar
o saldo apos a reserva. Os casos: saldo correto apos reservar, saldo nulo quando a contagem
falhou, e saldo zero na ultima adaptacao permitida.

No app, a decisao de exibicao e logica pura e testavel sem interface: a partir de que
tamanho o contador aparece, quando ele indica excesso, quando o botao fica desabilitado, e
a partir de que saldo o aviso aparece. Essa logica fica fora dos Composables.

## Riscos

`remaining` expoe ao cliente o quanto resta, o que informa um abusador sobre exatamente
onde esta o teto. O dado ja era deduzivel contando as proprias adaptacoes, e o valor para o
usuario legitimo supera esse ganho marginal para quem quer burlar.

O aviso de saldo baixo pode ser lido como pressao para pagar, num app que ainda nao vende
nada. O texto deve informar, nao sugerir upgrade.
