# Migracao da IA para Cloud Functions com Gemini

Status: Aprovado, nao implementado.

Data: 2026-09-16.

Relacionado: [16-ai-request-architecture.md](../../16-ai-request-architecture.md).

## Problema

O endpoint que protege a `GEMINI_API_KEY` roda em `backend/src/server.mjs`, um servidor
Node local. O app debug aponta para `http://10.0.2.2:8787`, o que exige a maquina do
desenvolvedor ligada. Sem um host, o app nao tem como adaptar receitas em producao, e a
unica alternativa seria embarcar a chave no APK.

Cloud Functions no projeto `receitanamedida` resolve o host e mantem a chave fora do
cliente. O plano Blaze ja esta ativo.

## Objetivo

A adaptacao de receitas passa a ser servida por uma Cloud Function v2 `onCall`, protegida
por App Check, com a mesma logica de prompt e o mesmo contrato `recipe-ai-v1` que existem
hoje.

Nao faz parte deste trabalho: mudar o prompt, o contrato, o schema ou o comportamento da
IA. A migracao e de transporte e hospedagem.

## Estrutura de Codigo

`gemini.mjs` e `schema.mjs` sao movidos para `functions/src/` e passam a ser a unica fonte
de verdade. O servidor local sobrevive a transicao importando desses arquivos, nunca
copiando-os.

```text
functions/
  package.json          type module, node 20, firebase-functions v2
  index.mjs             onCall: App Check, validacao de entrada, mapeamento de erro
  src/gemini.mjs        movido de backend/src/
  src/schema.mjs        movido de backend/src/
  test/gemini.test.mjs  movido de backend/test/
  .env.local            GEMINI_API_KEY para o emulador, fora do git
backend/
  src/server.mjs        importa ../../functions/src/gemini.mjs e schema.mjs
firebase.json
.firebaserc
```

`index.mjs` fica fino de proposito. Toda a logica de IA permanece em `gemini.mjs`, que
continua testavel por `node --test` sem subir Firebase.

## A Function

Cloud Functions v2, `onCall`, exportada como `adaptRecipe`.

| Config | Valor | Motivo |
| --- | --- | --- |
| `region` | `southamerica-east1` | Usuarios BR |
| `enforceAppCheck` | `true` | O SDK rejeita antes de executar codigo proprio |
| `secrets` | `GEMINI_API_KEY` | Secret Manager, injetada so em runtime |
| `timeoutSeconds` | `120` | Acima do `readTimeout` de 60s usado hoje no Android |
| `memory` | `512MiB` | |
| `maxInstances` | `10` | Teto de custo contra loop acidental |

`GEMINI_MODELS` vira `defineString`, nao secret: a lista de modelos nao e segredo e muda
com mais frequencia que a chave.

A funcao nao exige usuario autenticado. App Check atesta que a chamada veio do app; nao
existe conceito de conta no produto.

### Mapeamento de erros

O `onCall` converte falhas em `HttpsError` para que o SDK Android as entregue tipadas:

| Situacao | Codigo |
| --- | --- |
| `input_text` ausente ou nao string | `invalid-argument` |
| Resposta da IA fora do contrato | `internal` |
| Gemini indisponivel ou erro de rede | `unavailable` |
| Chave ausente na configuracao | `internal` |

A mensagem devolvida ao cliente nao repete detalhes internos do Gemini. O detalhe vai para
o log da Function.

## Android

`FunctionsRecipeAiClient` entra ao lado do `HttpRecipeAiClient`, implementando a mesma
interface `RecipeAiClient`. Os dois compartilham `RecipeAiJsonParser` e
`StructuredRecipeValidator`; so o transporte difere. A validacao do contrato continua no
cliente, como hoje.

`AiModule` escolhe a implementacao por `BuildConfig.USE_CLOUD_FUNCTIONS`.

Dependencias novas: plugin `google-services`, Firebase BOM, `firebase-functions-ktx`,
`firebase-appcheck-playintegrity` e, em debug, `firebase-appcheck-debug`.

App Check usa Play Integrity em release e o debug provider em debug. O token de debug e
registrado uma vez no console.

`RECIPE_AI_BASE_URL` permanece enquanto o `HttpRecipeAiClient` existir, e sai junto com
ele.

## Desenvolvimento Local

`firebase emulators:start --only functions` serve a Function; o build debug aponta o SDK
ao emulador por `useEmulator`. A chave local vem de `functions/.env.local`, nunca do
Secret Manager.

O servidor de `backend/` continua funcionando via `npm run dev --prefix backend` durante a
transicao, util para testar o prompt por `curl` sem passar pelo App Check.

## Testes

`functions/test/gemini.test.mjs` roda como hoje, por `node --test`, sem Firebase. Os testes
do Android que hoje cobrem o `HttpRecipeAiClient` continuam validos ate a remocao dele; o
`FunctionsRecipeAiClient` ganha cobertura equivalente com um `FirebaseFunctions` falso.

Nenhuma chamada real ao Gemini e feita nos testes.

## Criterio de Conclusao e Limpeza

A migracao esta validada quando um build release instalado adapta uma receita pela
Function, com App Check ativo e a chave apenas no Secret Manager.

Depois disso, em um commit separado:

- remover `backend/` inteiro
- remover `HttpRecipeAiClient` e seus testes
- remover `USE_CLOUD_FUNCTIONS` e `RECIPE_AI_BASE_URL`

## Riscos

Play Integrity exige o app registrado no Play Console com o SHA correto. Ate la, release
local nao passa no App Check; a validacao final depende de um build assinado pela chave
cadastrada.

Cold start da Function soma latencia perceptivel a uma operacao que ja leva segundos. Se
incomodar, `minInstances: 1` resolve, com custo fixo. Fica de fora agora por YAGNI.
