# Limite de Uso e Custo das Requisicoes de IA

Status: Aprovado, nao implementado.

Data: 2026-09-16.

Relacionado: [migracao para Cloud Functions](2026-09-16-cloud-functions-gemini-design.md),
[16-ai-request-architecture.md](../../16-ai-request-architecture.md).

## Problema

A Function `adaptRecipe` esta publicada e protegida por App Check, o que impede chamadas
de fora do app. Nada impede, porem, que uma unica instalacao consuma sozinha toda a cota
diaria do Gemini.

A cota e o fator escasso: 520 requisicoes por dia no nivel gratuito. Se uma instalacao
gastar tudo, o app para para todos os demais. O risco nao e financeiro, e de
indisponibilidade: sem billing vinculado, o Gemini recusa com 429 em vez de cobrar.

Tres problemas adjacentes, todos no mesmo codigo:

- Nao existe limite de tamanho para o texto de entrada. O antigo `server.mjs` recusava
  payloads acima de 1MB; essa protecao saiu com ele.
- O custo real por adaptacao e desconhecido. `extractOutputText` descarta o
  `usageMetadata` que o Gemini devolve em toda resposta.
- O schema exige `preparation.original_text`, que o app nunca le. O modelo gera o modo de
  preparo original inteiro e o resultado e descartado.

## Objetivo

Conter o uso por instalacao, proteger a cota diaria do app, limitar a entrada e passar a
medir o custo real.

Fora de escopo: monetizacao (anuncios, premium), migracao para o nivel pago do Gemini,
context caching e reducao do prompt. Todas essas decisoes dependem dos dados que a
instrumentacao desta spec vai produzir.

## Identidade

Firebase Anonymous Auth. O UID chega em `request.auth.uid` dentro do callable, sem codigo
de transporte, e o SDK Android o persiste entre sessoes.

Reinstalar o app ou limpar os dados gera um UID novo. Isso e aceito conscientemente: o
objetivo e conter uso desproporcional do dia a dia, nao deter um atacante determinado.
Quem quisesse burlar ja teria que contornar o App Check antes.

A Function passa a exigir autenticacao: requisicao sem `request.auth` e recusada com
`unauthenticated`.

## Contagem

Firestore, colecao `rate_limits`, dois formatos de documento:

| Documento | Conteudo |
| --- | --- |
| `rate_limits/{uid}` | `{ day: "2026-09-16", count: 7 }` |
| `rate_limits/_app` | `{ day: "2026-09-16", count: 213 }` |

Um documento por instalacao, sobrescrito quando o dia muda. Nao cresce indefinidamente e
dispensa rotina de limpeza.

O incremento roda dentro de uma transacao do Firestore. Sem isso, chamadas simultaneas da
mesma instalacao leem o mesmo contador e furam o limite.

Custo: duas leituras e duas escritas por adaptacao. Com 520 adaptacoes diarias sao ~1.000
de cada, contra um nivel gratuito de 50.000 leituras e 20.000 escritas por dia.

### Limites

| Limite | Valor | Origem |
| --- | --- | --- |
| Por instalacao, por dia | 10 | Remote Config, com `defineInt` de fallback |
| Global do app, por dia | 500 | Remote Config, com `defineInt` de fallback |
| Tamanho do `input_text` | 8.000 caracteres | `defineInt` |

O teto global e 500, nao 520: a margem evita que o usuario receba o 429 cru do Gemini em
vez da mensagem do app.

Os dois limites de uso vem do Remote Config server-side, lido com `getServerTemplate()` do
Admin SDK e avaliado por invocacao sobre o template cacheado na instancia. O motivo e o
momento de uso: quando esses numeros precisam mudar, normalmente ha um abuso em curso ou a
cota derretendo, e ajustar pelo console em segundos e qualitativamente diferente de rodar
um deploy.

Se o template nao carregar, valem os `defineInt`. Uma indisponibilidade de configuracao nao
pode deixar a Function sem limite nenhum.

O limite de tamanho da entrada permanece apenas em `defineInt`. Ele nao e politica que se
ajusta durante um incidente, e sim protecao estrutural; mante-lo fora do Remote Config evita
que uma configuracao remota mal preenchida abra a porta para entradas gigantes.

### O dia

O dia vira a meia-noite em `America/Sao_Paulo`. Em UTC o limite resetaria as 21h no
horario de Brasilia, e o usuario que recebesse "volte amanha" as 20h veria o contador
zerar uma hora depois.

### Ordem das operacoes

O contador incrementa antes da chamada ao Gemini. Verificar depois permitiria disparar
dezenas de chamadas simultaneas dentro do limite.

Se o Gemini falhar, o credito e devolvido: uma falha de infraestrutura nao pode consumir
uma das dez adaptacoes do usuario.

Se o Gemini responder mas a resposta ficar fora do contrato, o credito nao e devolvido: o
Gemini respondeu, os tokens foram cobrados e uma das requisicoes diarias ja foi gasta.
Devolver aqui permitiria reenviar indefinidamente uma entrada que reproduz a falha de
validacao, queimando cota real sem o contador jamais subir. So a falha da chamada ao
Gemini (`deps.adapt`) justifica devolucao; a reprovacao pelo `deps.validate` nao.

### Quando o Firestore falha

A adaptacao prossegue, e a falha vai para o log. Uma indisponibilidade do Firestore
derrubando o app inteiro e pior que o risco de algumas chamadas nao contabilizadas em um
evento raro.

## Validacao de Entrada

`input_text` acima de 8.000 caracteres e recusado com `invalid-argument`. O mesmo teto se
aplica individualmente a `item_name_text` e `quantity_text`: `buildGeminiRequest` envia os
tres campos ao modelo, e um cliente que contorne o App Check poderia mandar `input_text`
minusculo e um dos outros dois campos arbitrariamente grande, reservando um unico credito
para um prompt gigante. Cada campo e validado contra o mesmo limite antes da reserva.

A validacao existe nos dois lados, com papeis distintos: no app, para avisar antes de
consumir uma das dez adaptacoes do usuario; na Function, porque e ela a autoridade e o
cliente pode ser contornado.

O limite conta caracteres do texto ja normalizado por `prepareRecipeInput`.

## Erros e Mensagens

Dois codigos novos, ambos `resource-exhausted`, distinguidos por `details.scope`:

| Situacao | `details` | `RecipeAiError` |
| --- | --- | --- |
| Instalacao atingiu o limite do dia | `{ scope: "user", limit }` | `DailyLimitReached` |
| App atingiu a cota do dia | `{ scope: "app", limit }` | `AppQuotaReached` |
| Entrada acima do limite de caracteres | `{ limit }` | `InputTooLong` |

O `limit` viaja no erro porque os limites sao configuraveis em tempo de execucao. Uma
mensagem com o numero fixo no `strings.xml` passaria a mentir no instante em que o valor
mudasse no Remote Config, sem nenhum sinal de que esta errada. As strings usam `%d` e
recebem o valor que a Function informou.

As mensagens ficam em `strings.xml` nos quatro idiomas ja suportados (`values`,
`values-en`, `values-es`, `values-pt`), seguindo o padrao dos casos existentes de
`RecipeAiError`.

Para o limite da instalacao, a mensagem informa que o limite e diario e convida a voltar
no dia seguinte. Para a cota do app, deixa claro que o limite e do aplicativo e nao do
usuario — quem nao gastou sua cota nao deve ser levado a pensar que gastou.

Isso obriga `FunctionsRecipeAiClient` a ler `FirebaseFunctionsException.code` e `details`,
em vez de colapsar toda falha numa unica string. Essa era uma pendencia conhecida da
migracao anterior. Qualquer erro fora dos tres casos acima continua caindo em
`RequestFailed`.

## Instrumentacao

Toda resposta do Gemini traz `usageMetadata` com `promptTokenCount`,
`candidatesTokenCount` e `totalTokenCount`. Hoje `extractOutputText` descarta esse objeto.

A Function passa a registrar, por chamada, uma linha estruturada com: modelo usado,
tokens de entrada, tokens de saida, e tamanho em caracteres do `input_text`.

O log nao contem o texto da receita nem o UID. O objetivo e dimensionar custo e
distribuicao de tamanho de entrada, nao rastrear usuarios.

Esses numeros substituem estimativas em toda decisao futura: se vale pagar pelo nivel
maior do Gemini, se anuncios cobrem o custo, se o limite de 8.000 esta bem calibrado e se
comprimir o prompt compensa.

## Reducao de Custo Imediata

`preparation.original_text` sai do schema, do parser Android e do modelo `AdaptedPreparation`.

A UI ([MainActivity.kt:1583](../../../app/src/main/java/br/com/receitanamedida/MainActivity.kt))
e o compartilhamento ([RecipeShareHtml.kt:58](../../../app/src/main/java/br/com/receitanamedida/core/share/RecipeShareHtml.kt))
usam apenas `adapted_text`. O campo original e gerado, cobrado a US$ 3,75 por milhao de
tokens de saida, e descartado. O texto original ja esta no dispositivo: foi ele que o
enviou.

Em uma receita completa o modo de preparo costuma ser o maior bloco da resposta, o que
torna esta a maior economia isolada disponivel sem perda funcional.

`items[].original_text` permanece: e exibido como medida original na tela e nos
compartilhamentos.

`propertyOrdering` permanece no schema. Removendo-o economizariam-se cerca de 300 tokens
de entrada por chamada, menos de US$ 0,00025, ao custo de perder a ordem deterministica de
geracao. Nao compensa.

## Testes

`handleAdaptRecipe` ja recebe suas dependencias por injecao; o limitador entra pela mesma
porta. Os cenarios cobertos sem Firestore e sem rede:

- dentro do limite, incrementa e prossegue
- exatamente no limite, recusa com `resource-exhausted` e `scope: user`
- cota global atingida, recusa com `scope: app` antes de verificar o usuario
- dia diferente do registrado, contador reinicia
- Gemini falhou, credito devolvido
- Firestore indisponivel, adaptacao prossegue
- entrada acima do limite, recusa com `invalid-argument`
- Remote Config indisponivel, valem os limites de fallback

No Android, `FunctionsRecipeAiClientTest` ganha casos para cada codigo de erro mapeado,
usando o `CallableInvoker` falso que ja existe.

Nenhum teste chama o Gemini, o Firestore ou a rede.

## Riscos

O limite por instalacao e contornavel reinstalando o app. Isso e inerente a qualquer
identidade sem login e foi aceito. O teto global e a rede que segura esse caso.

Anonymous Auth cria um registro de usuario no Firebase por instalacao. Sao gratuitos e sem
dado pessoal, mas acumulam; se um dia incomodarem, o Firebase permite limpeza de contas
anonimas inativas.

Um valor invalido no Remote Config (texto onde se espera numero, ou zero) poderia zerar o
limite e bloquear todo mundo. A leitura precisa validar o que recebe e cair no fallback
quando o valor nao for um inteiro positivo.

A remocao de `preparation.original_text` muda o contrato `recipe-ai-v1`. Receitas ja
salvas no dispositivo com o campo preenchido continuam validas, porque o parser passa a
ignora-lo em vez de exigi-lo.
