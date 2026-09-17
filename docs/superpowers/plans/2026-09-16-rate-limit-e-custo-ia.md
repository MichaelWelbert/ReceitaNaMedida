# Limite de Uso e Custo das Requisicoes de IA - Plano de Implementacao

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Conter o uso do Gemini por instalacao e no total diario do app, limitar o tamanho da entrada, medir o custo real por chamada e parar de pedir ao modelo um campo que o app descarta.

**Architecture:** O limitador vive em `functions/src/rateLimiter.mjs`, puro e testavel, recebendo o Firestore por injecao. O `handleAdaptRecipe` ganha as novas verificacoes pela mesma porta de injecao que ja usa. No Android, Anonymous Auth fornece o UID, e o cliente passa a ler os codigos de erro tipados que a Function ja devolvia e ele descartava.

**Tech Stack:** Node 22, firebase-functions v2, firebase-admin (Firestore e Remote Config server-side), Kotlin, Hilt, Firebase Auth.

## Global Constraints

- Branch de trabalho: criar `rate-limit-ia` a partir de `cloud-functions-gemini`.
- Projeto Firebase `receitanamedida`, regiao `southamerica-east1`, package `br.com.receitanamedida`.
- Limites, nunca constantes no codigo: **10** por instalacao/dia e **500** global/dia vem do Remote Config, com `defineInt` de mesmo valor como fallback; **8000** caracteres de `input_text` fica apenas no `defineInt`.
- O limite aplicado viaja no `details` do erro, e as mensagens usam `%d`. Nenhum numero de limite pode ficar fixo em `strings.xml`.
- O dia vira a meia-noite em `America/Sao_Paulo`.
- Envelope do callable nas duas direcoes: `{ "payload": "<json string>" }`.
- `PROMPT_VERSION` (`recipe-ai-layered-v1`) e `SCHEMA_VERSION` (`recipe-ai-v1`) permanecem inalterados. O texto do `systemPrompt` nao muda neste plano.
- `GEMINI_API_KEY` nunca aparece em codigo, log ou git.
- O log de instrumentacao nao contem o texto da receita nem o UID.
- Node >= 22, ESM. Comentarios em codigo em portugues, so onde o "porque" nao e obvio.
- Documentacao do projeto e escrita sem acentuacao. Strings de UI levam acentuacao normal.
- Quatro idiomas em `app/src/main/res/`: `values`, `values-en`, `values-es`, `values-pt`.
- Mensagens de commit em ingles, terminando com `Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>`.
- O working tree contem mudancas de UI nao relacionadas (`MainActivity.kt`, `core/designsystem/`, PNGs em `drawable-nodpi/`). Nunca use `git add -A`, `git add .` ou `git commit -a`; adicione caminhos explicitamente e confira com `git show --stat HEAD`.

---

### Task 1: Remover `preparation.original_text`

O app nunca le esse campo, mas o schema o exige, entao o modelo gera o modo de preparo original inteiro e o resultado e descartado. Como a saida custa cinco vezes mais que a entrada, e a maior economia disponivel sem perda funcional.

**Files:**
- Modify: `functions/src/schema.mjs` (bloco `preparation`)
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/model/RecipeAiModels.kt` (`AdaptedPreparation`)
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/model/RecipeAiJsonParser.kt`
- Test: `app/src/test/java/br/com/receitanamedida/core/ai/model/RecipeAiJsonParserTest.kt`

**Interfaces:**
- Consumes: nada.
- Produces: `AdaptedPreparation(adaptedText: String?)` — construtor com um unico parametro, usado por qualquer task posterior que construa esse tipo.

- [ ] **Step 1: Criar a branch e confirmar o estado atual**

```bash
git checkout -b rate-limit-ia
npm test --prefix functions
./gradlew :app:testDebugUnitTest
```

Expected: 16 testes passando em `functions`, e `BUILD SUCCESSFUL` no Android. Se falhar aqui, pare: o problema e anterior a este plano.

- [ ] **Step 2: Escrever o teste que falha**

Em `app/src/test/java/br/com/receitanamedida/core/ai/model/RecipeAiJsonParserTest.kt`, acrescentar:

```kotlin
    @Test
    fun `parse ignora original_text do preparo`() {
        val json = """
            {
              "schema_version": "recipe-ai-v1",
              "title": "Bolo simples",
              "target": { "profile": "br_metric" },
              "groups": [
                {
                  "name": "Ingredientes",
                  "items": [
                    {
                      "id": "1",
                      "original_text": "2 xicaras de farinha",
                      "name": "farinha de trigo",
                      "normalized_quantity": 2.0,
                      "normalized_unit": "cup",
                      "converted_quantity": 240.0,
                      "converted_unit": "g",
                      "approximate": true,
                      "optional": false,
                      "alternatives": [],
                      "confidence": "medium"
                    }
                  ]
                }
              ],
              "preparation": {
                "original_text": "Misture tudo e asse a 180 C.",
                "adapted_text": "Misture tudo e asse a 350 F."
              },
              "metadata": null
            }
        """.trimIndent()

        val recipe = RecipeAiJsonParser.parse(json)

        assertThat(recipe.preparation?.adaptedText).isEqualTo("Misture tudo e asse a 350 F.")
    }
```

Este teste garante que uma receita antiga, salva no dispositivo com o campo preenchido, continua sendo lida sem erro depois da mudanca.

Se o arquivo de teste usar outro import de assercao, siga o que ja existe nele.

- [ ] **Step 3: Rodar o teste**

Run: `./gradlew :app:testDebugUnitTest --tests "*RecipeAiJsonParserTest*"`
Expected: PASS. O parser atual ja aceita esse JSON; o teste existe para provar que continuara aceitando depois dos proximos steps.

- [ ] **Step 4: Remover o campo do schema**

Em `functions/src/schema.mjs`, substituir o bloco `preparation` inteiro por:

```javascript
    preparation: {
      type: "OBJECT",
      nullable: true,
      required: ["adapted_text"],
      propertyOrdering: ["adapted_text"],
      properties: {
        adapted_text: { type: "STRING", nullable: true }
      }
    },
```

- [ ] **Step 5: Ajustar `validateRecipeContract` se ele exigir o campo**

Run: `grep -n "original_text" functions/src/schema.mjs`

Se alguma linha da funcao `validateRecipeContract` verificar `preparation.original_text`, remova essa verificacao. Se a busca so retornar ocorrencias dentro de `items` ou `alternatives`, nao mexa em nada — esses permanecem.

- [ ] **Step 6: Remover do modelo Android**

Em `app/src/main/java/br/com/receitanamedida/core/ai/model/RecipeAiModels.kt`, trocar a data class por:

```kotlin
data class AdaptedPreparation(
    val adaptedText: String?,
)
```

- [ ] **Step 7: Remover do parser e do serializador**

Em `app/src/main/java/br/com/receitanamedida/core/ai/model/RecipeAiJsonParser.kt`, no metodo `parse`, trocar o bloco de `preparation` por:

```kotlin
            preparation = root.optJSONObject("preparation")?.let {
                AdaptedPreparation(
                    adaptedText = it.optStringOrNull("adapted_text"),
                )
            },
```

E em `recipeJson`, trocar o bloco de `preparation` por:

```kotlin
            .put(
                "preparation",
                recipe.preparation?.let {
                    JSONObject().put("adapted_text", it.adaptedText)
                },
            )
```

- [ ] **Step 8: Corrigir os usos restantes**

Run: `grep -rn "originalText" app/src/main/java --include="*.kt" | grep -i prepar`
Expected: nenhuma ocorrencia. Se houver, e um uso de `AdaptedPreparation.originalText` que precisa sair.

Run: `grep -rn "AdaptedPreparation(" app/src --include="*.kt"`

Cada construcao com dois argumentos precisa passar a ter um. Ajuste todas.

- [ ] **Step 9: Rodar tudo**

```bash
npm test --prefix functions && ./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Expected: 16 testes em `functions` e `BUILD SUCCESSFUL`.

- [ ] **Step 10: Commit**

```bash
git add functions/src/schema.mjs \
  app/src/main/java/br/com/receitanamedida/core/ai/model/ \
  app/src/test/java/br/com/receitanamedida/core/ai/model/
git commit -m "Stop asking the model for preparation text the app discards

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 2: Instrumentar o uso de tokens

Toda resposta do Gemini traz `usageMetadata`, e hoje `extractOutputText` descarta o objeto inteiro. Sem esses numeros, qualquer decisao sobre custo e estimativa.

**Files:**
- Modify: `functions/src/gemini.mjs` (`requestGeminiModel`)
- Test: `functions/test/usage.test.mjs`

**Interfaces:**
- Consumes: nada.
- Produces: `buildUsageLog({ model, usageMetadata, inputLength })` exportada de `functions/src/gemini.mjs`, devolvendo um objeto plano com `model`, `input_tokens`, `output_tokens`, `total_tokens`, `input_chars`.

- [ ] **Step 1: Escrever os testes que falham**

Criar `functions/test/usage.test.mjs`:

```javascript
import test from "node:test";
import assert from "node:assert/strict";

import { buildUsageLog } from "../src/gemini.mjs";

test("extrai os contadores de token da resposta", () => {
  const log = buildUsageLog({
    model: "gemini-3.6-flash",
    usageMetadata: { promptTokenCount: 2100, candidatesTokenCount: 1800, totalTokenCount: 3900 },
    inputLength: 1234
  });

  assert.equal(log.model, "gemini-3.6-flash");
  assert.equal(log.input_tokens, 2100);
  assert.equal(log.output_tokens, 1800);
  assert.equal(log.total_tokens, 3900);
  assert.equal(log.input_chars, 1234);
});

test("tolera resposta sem usageMetadata", () => {
  const log = buildUsageLog({ model: "gemini-3.6-flash", usageMetadata: undefined, inputLength: 10 });

  assert.equal(log.input_tokens, null);
  assert.equal(log.output_tokens, null);
  assert.equal(log.total_tokens, null);
  assert.equal(log.input_chars, 10);
});

test("nao inclui texto da receita nem identificador de usuario", () => {
  const log = buildUsageLog({
    model: "gemini-3.6-flash",
    usageMetadata: { promptTokenCount: 1, candidatesTokenCount: 1, totalTokenCount: 2 },
    inputLength: 500
  });

  const keys = Object.keys(log).sort();
  assert.deepEqual(keys, ["input_chars", "input_tokens", "model", "output_tokens", "total_tokens"]);
});
```

- [ ] **Step 2: Rodar para ver falhar**

Run: `npm test --prefix functions`
Expected: FAIL com `buildUsageLog is not a function` ou erro de import.

- [ ] **Step 3: Implementar**

Em `functions/src/gemini.mjs`, acrescentar:

```javascript
export function buildUsageLog({ model, usageMetadata, inputLength }) {
  return {
    model,
    input_tokens: usageMetadata?.promptTokenCount ?? null,
    output_tokens: usageMetadata?.candidatesTokenCount ?? null,
    total_tokens: usageMetadata?.totalTokenCount ?? null,
    input_chars: inputLength
  };
}
```

- [ ] **Step 4: Registrar o log na chamada real**

Em `functions/src/gemini.mjs`, dentro de `requestGeminiModel`, logo apos a linha `const text = extractOutputText(body);`, inserir:

```javascript
  console.log("gemini_usage", JSON.stringify(buildUsageLog({
    model,
    usageMetadata: body?.usageMetadata,
    inputLength: (request.input_text ?? "").length
  })));
```

- [ ] **Step 5: Rodar os testes**

Run: `npm test --prefix functions`
Expected: 19 testes passando (16 anteriores + 3 novos).

- [ ] **Step 6: Commit**

```bash
git add functions/src/gemini.mjs functions/test/usage.test.mjs
git commit -m "Record real token usage per Gemini call

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 3: Anonymous Auth no Android

A Function vai passar a exigir `request.auth`. Esta task precisa vir antes disso, senao o app para de funcionar entre um deploy e o outro.

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `app/build.gradle.kts` (dependencies)
- Create: `app/src/main/java/br/com/receitanamedida/core/ai/client/AnonymousAuthenticator.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/client/FirebaseCallableInvoker.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/core/di/AiModule.kt`

**Interfaces:**
- Consumes: `FirebaseCallableInvoker(functions: FirebaseFunctions)` da migracao anterior.
- Produces: `AnonymousAuthenticator(auth: FirebaseAuth)` com `suspend fun ensureSignedIn()`. `FirebaseCallableInvoker(functions, authenticator)` — construtor com dois parametros.

- [ ] **Step 1: Habilitar Anonymous Auth no console**

Firebase Console > Authentication > Sign-in method > Anonymous > Ativar.

Sem isso, `signInAnonymously()` falha com `CONFIGURATION_NOT_FOUND`. Esta e uma acao no console, nao no codigo.

- [ ] **Step 2: Declarar a dependencia**

Em `gradle/libs.versions.toml`, na secao `[libraries]`, acrescentar:

```toml
firebase-auth = { module = "com.google.firebase:firebase-auth" }
```

A versao vem do BOM ja declarado; nao acrescente `version.ref`.

Em `app/build.gradle.kts`, junto das outras linhas do Firebase:

```kotlin
    implementation(libs.firebase.auth)
```

- [ ] **Step 3: Criar o autenticador**

`app/src/main/java/br/com/receitanamedida/core/ai/client/AnonymousAuthenticator.kt`:

```kotlin
package br.com.receitanamedida.core.ai.client

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AnonymousAuthenticator(
    private val auth: FirebaseAuth,
) {
    suspend fun ensureSignedIn() {
        if (auth.currentUser != null) return
        auth.signInAnonymously().await()
    }
}
```

- [ ] **Step 4: Garantir a sessao antes de cada chamada**

Substituir `app/src/main/java/br/com/receitanamedida/core/ai/client/FirebaseCallableInvoker.kt` por:

```kotlin
package br.com.receitanamedida.core.ai.client

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

class FirebaseCallableInvoker(
    private val functions: FirebaseFunctions,
    private val authenticator: AnonymousAuthenticator,
) : CallableInvoker {
    override suspend fun call(payload: String): String {
        // A Function exige request.auth; garantir a sessao aqui evita a corrida
        // de uma primeira chamada disparada antes do login anonimo terminar.
        authenticator.ensureSignedIn()

        val result = functions
            .getHttpsCallable("adaptRecipe")
            .call(mapOf("payload" to payload))
            .await()

        @Suppress("UNCHECKED_CAST")
        val data = result.data as? Map<String, Any?>
            ?: error("Resposta da function em formato inesperado.")
        return data["payload"] as? String
            ?: error("Resposta da function sem payload.")
    }
}
```

- [ ] **Step 5: Prover as dependencias no Hilt**

Em `app/src/main/java/br/com/receitanamedida/core/di/AiModule.kt`, acrescentar os imports:

```kotlin
import br.com.receitanamedida.core.ai.client.AnonymousAuthenticator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
```

Acrescentar o provider:

```kotlin
    @Provides
    @Singleton
    fun provideAnonymousAuthenticator(): AnonymousAuthenticator =
        AnonymousAuthenticator(Firebase.auth)
```

E no `provideRecipeAiClient`, passar o autenticador ao invoker. O metodo passa a receber `authenticator: AnonymousAuthenticator` como parametro e a construir:

```kotlin
            invoker = FirebaseCallableInvoker(functions, authenticator),
```

- [ ] **Step 6: Compilar e testar**

Run: `./gradlew :app:assembleDebug :app:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`. Os testes de `FunctionsRecipeAiClientTest` usam o `CallableInvoker` falso e nao sao afetados.

- [ ] **Step 7: Verificar no dispositivo**

```bash
./gradlew :app:installDebug
adb logcat -c && adb shell am force-stop br.com.receitanamedida && adb shell monkey -p br.com.receitanamedida -c android.intent.category.LAUNCHER 1
```

Adapte uma receita no app, depois:

```bash
adb logcat -d | grep -i "FirebaseAuth\|signInAnonymously"
```

Expected: nenhum erro de autenticacao, e a adaptacao funciona como antes. A Function ainda nao exige auth, entao esta task nao pode quebrar nada.

- [ ] **Step 8: Commit**

```bash
git add gradle/libs.versions.toml app/build.gradle.kts \
  app/src/main/java/br/com/receitanamedida/core/ai/client/ \
  app/src/main/java/br/com/receitanamedida/core/di/AiModule.kt
git commit -m "Sign in anonymously before calling the function

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 4: O limitador, puro e testavel

Toda a regra de contagem num modulo que nao importa Firebase nem Firestore: recebe um acessor de documento por injecao. E o que permite testar dia virando, limite estourando e credito devolvido sem rede.

**Files:**
- Create: `functions/src/rateLimiter.mjs`
- Test: `functions/test/rateLimiter.test.mjs`

**Interfaces:**
- Consumes: nada.
- Produces, exportadas de `functions/src/rateLimiter.mjs`:
  - `dayKey(date, timeZone)` devolve `"YYYY-MM-DD"`.
  - `nextCount(doc, day)` devolve o proximo valor do contador, reiniciando quando o dia difere.
  - `createRateLimiter({ runTransaction, docRef, limits, now })` devolve `{ reserve(uid), release(uid) }`, onde `reserve` lanca `RateLimitError` com `scope` igual a `"user"` ou `"app"`.
  - `RateLimitError(scope, limit, message)`, com as propriedades `scope`, `limit` e `message`.

- [ ] **Step 1: Escrever os testes que falham**

Criar `functions/test/rateLimiter.test.mjs`:

```javascript
import test from "node:test";
import assert from "node:assert/strict";

import { dayKey, nextCount, createRateLimiter, RateLimitError } from "../src/rateLimiter.mjs";

test("dayKey usa o fuso informado", () => {
  // 2026-09-17T02:00:00Z ainda e dia 16 em Sao Paulo (UTC-3).
  const date = new Date("2026-09-17T02:00:00Z");

  assert.equal(dayKey(date, "America/Sao_Paulo"), "2026-09-16");
  assert.equal(dayKey(date, "UTC"), "2026-09-17");
});

test("nextCount incrementa quando o dia e o mesmo", () => {
  assert.equal(nextCount({ day: "2026-09-16", count: 4 }, "2026-09-16"), 5);
});

test("nextCount reinicia quando o dia mudou", () => {
  assert.equal(nextCount({ day: "2026-09-15", count: 9 }, "2026-09-16"), 1);
});

test("nextCount comeca em 1 quando nao ha documento", () => {
  assert.equal(nextCount(undefined, "2026-09-16"), 1);
});

function fakeStore(initial = {}) {
  const docs = { ...initial };
  return {
    docs,
    docRef: id => id,
    runTransaction: async fn => fn({
      get: async id => ({ exists: id in docs, data: () => docs[id] }),
      set: (id, value) => { docs[id] = value; }
    })
  };
}

const limits = { perUser: 10, perApp: 500 };
const now = () => new Date("2026-09-16T12:00:00Z");

test("reserve incrementa usuario e app", async () => {
  const store = fakeStore();
  const limiter = createRateLimiter({ ...store, limits, now });

  await limiter.reserve("uid-1");

  assert.equal(store.docs["uid-1"].count, 1);
  assert.equal(store.docs["_app"].count, 1);
});

test("reserve recusa com scope user ao atingir o limite da instalacao", async () => {
  const store = fakeStore({ "uid-1": { day: "2026-09-16", count: 10 } });
  const limiter = createRateLimiter({ ...store, limits, now });

  await assert.rejects(
    () => limiter.reserve("uid-1"),
    error => error instanceof RateLimitError && error.scope === "user" && error.limit === 10
  );
});

test("reserve recusa com scope app ao atingir a cota global", async () => {
  const store = fakeStore({ "_app": { day: "2026-09-16", count: 500 } });
  const limiter = createRateLimiter({ ...store, limits, now });

  await assert.rejects(
    () => limiter.reserve("uid-1"),
    error => error instanceof RateLimitError && error.scope === "app" && error.limit === 500
  );
});

test("a cota global e verificada antes da do usuario", async () => {
  const store = fakeStore({
    "_app": { day: "2026-09-16", count: 500 },
    "uid-1": { day: "2026-09-16", count: 10 }
  });
  const limiter = createRateLimiter({ ...store, limits, now });

  await assert.rejects(
    () => limiter.reserve("uid-1"),
    error => error.scope === "app"
  );
});

test("contador do usuario reinicia quando o dia virou", async () => {
  const store = fakeStore({ "uid-1": { day: "2026-09-15", count: 10 } });
  const limiter = createRateLimiter({ ...store, limits, now });

  await limiter.reserve("uid-1");

  assert.equal(store.docs["uid-1"].count, 1);
});

test("release devolve o credito das duas contagens", async () => {
  const store = fakeStore({
    "uid-1": { day: "2026-09-16", count: 3 },
    "_app": { day: "2026-09-16", count: 40 }
  });
  const limiter = createRateLimiter({ ...store, limits, now });

  await limiter.release("uid-1");

  assert.equal(store.docs["uid-1"].count, 2);
  assert.equal(store.docs["_app"].count, 39);
});

test("release nunca leva o contador abaixo de zero", async () => {
  const store = fakeStore({ "uid-1": { day: "2026-09-16", count: 0 } });
  const limiter = createRateLimiter({ ...store, limits, now });

  await limiter.release("uid-1");

  assert.equal(store.docs["uid-1"].count, 0);
});

test("release de um dia antigo nao altera o contador do dia atual", async () => {
  const store = fakeStore({ "uid-1": { day: "2026-09-15", count: 7 } });
  const limiter = createRateLimiter({ ...store, limits, now });

  await limiter.release("uid-1");

  assert.equal(store.docs["uid-1"].count, 7);
  assert.equal(store.docs["uid-1"].day, "2026-09-15");
});
```

- [ ] **Step 2: Rodar para ver falhar**

Run: `npm test --prefix functions`
Expected: FAIL com `Cannot find module ../src/rateLimiter.mjs`.

- [ ] **Step 3: Implementar**

Criar `functions/src/rateLimiter.mjs`:

```javascript
export const APP_DOC_ID = "_app";

export class RateLimitError extends Error {
  constructor(scope, limit, message) {
    super(message);
    this.name = "RateLimitError";
    this.scope = scope;
    this.limit = limit;
  }
}

export function dayKey(date, timeZone) {
  // en-CA formata como YYYY-MM-DD, que ordena e compara como string.
  return new Intl.DateTimeFormat("en-CA", {
    timeZone,
    year: "numeric",
    month: "2-digit",
    day: "2-digit"
  }).format(date);
}

export function nextCount(doc, day) {
  if (!doc || doc.day !== day) return 1;
  return (doc.count ?? 0) + 1;
}

export function createRateLimiter({ runTransaction, docRef, limits, now, timeZone = "America/Sao_Paulo" }) {
  return {
    async reserve(uid) {
      const day = dayKey(now(), timeZone);

      await runTransaction(async tx => {
        const appSnap = await tx.get(docRef(APP_DOC_ID));
        const userSnap = await tx.get(docRef(uid));

        const appDoc = appSnap.exists ? appSnap.data() : undefined;
        const userDoc = userSnap.exists ? userSnap.data() : undefined;

        const appNext = nextCount(appDoc, day);
        if (appNext > limits.perApp) {
          throw new RateLimitError("app", limits.perApp, "Cota diaria do app atingida.");
        }

        const userNext = nextCount(userDoc, day);
        if (userNext > limits.perUser) {
          throw new RateLimitError("user", limits.perUser, "Limite diario da instalacao atingido.");
        }

        tx.set(docRef(APP_DOC_ID), { day, count: appNext });
        tx.set(docRef(uid), { day, count: userNext });
      });
    },

    async release(uid) {
      const day = dayKey(now(), timeZone);

      await runTransaction(async tx => {
        const appSnap = await tx.get(docRef(APP_DOC_ID));
        const userSnap = await tx.get(docRef(uid));

        const appDoc = appSnap.exists ? appSnap.data() : undefined;
        const userDoc = userSnap.exists ? userSnap.data() : undefined;

        // Devolver credito de um dia que ja virou mexeria num contador que nao
        // foi o incrementado; nesse caso nao ha o que devolver.
        if (appDoc?.day === day) {
          tx.set(docRef(APP_DOC_ID), { day, count: Math.max(0, (appDoc.count ?? 0) - 1) });
        }
        if (userDoc?.day === day) {
          tx.set(docRef(uid), { day, count: Math.max(0, (userDoc.count ?? 0) - 1) });
        }
      });
    }
  };
}
```

- [ ] **Step 4: Rodar os testes**

Run: `npm test --prefix functions`
Expected: 30 testes passando (19 anteriores + 11 novos).

- [ ] **Step 5: Commit**

```bash
git add functions/src/rateLimiter.mjs functions/test/rateLimiter.test.mjs
git commit -m "Add daily rate limiter with per-install and app-wide counters

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 5: Ligar o limitador, a autenticacao e o limite de entrada na Function

Aqui o handler passa a exigir `request.auth`, recusar entradas grandes e consultar o limitador. A Function ganha o Firestore e os tres parametros configuraveis.

**Files:**
- Modify: `functions/src/handler.mjs`
- Create: `functions/src/limits.mjs`
- Modify: `functions/index.mjs`
- Test: `functions/test/handler.test.mjs`, `functions/test/limits.test.mjs`

**Interfaces:**
- Consumes: `createRateLimiter`, `RateLimitError(scope, limit, message)` da Task 4; `handleAdaptRecipe(data, deps)` existente.
- Produces: `handleAdaptRecipe(data, context, deps)` — tres parametros, onde `context` e `{ uid }` e `deps` passa a incluir `limiter` e `maxInputChars`. `resolveLimits(values, fallback)` de `functions/src/limits.mjs`, devolvendo `{ perUser, perApp }`. Todo erro de limite carrega `details` com `limit`, consumido pela Task 6.

- [ ] **Step 1: Escrever os testes que falham**

Em `functions/test/handler.test.mjs`, os testes existentes chamam `handleAdaptRecipe(data, deps)` com dois argumentos. Todos passam a receber o contexto no meio: `handleAdaptRecipe(data, { uid: "uid-1" }, deps)`. Atualize as chamadas existentes e acrescente `limiter` e `maxInputChars` ao `okDeps`:

```javascript
const noopLimiter = { reserve: async () => {}, release: async () => {} };
const okDeps = {
  adapt: async () => recipe,
  validate: () => [],
  limiter: noopLimiter,
  maxInputChars: 8000
};
```

Depois acrescentar os casos novos:

```javascript
import { RateLimitError } from "../src/rateLimiter.mjs";

test("rejeita chamada sem uid com unauthenticated", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      {},
      okDeps
    ),
    error => error.code === "unauthenticated"
  );
});

test("rejeita entrada acima do limite com invalid-argument e informa o limite", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "x".repeat(8001) }) },
      { uid: "uid-1" },
      okDeps
    ),
    error => error.code === "invalid-argument" && error.details?.limit === 8000
  );
});

test("aceita entrada exatamente no limite", async () => {
  const result = await handleAdaptRecipe(
    { payload: JSON.stringify({ input_text: "x".repeat(8000) }) },
    { uid: "uid-1" },
    okDeps
  );

  assert.ok(result.payload);
});

test("limite da instalacao vira resource-exhausted com scope user", async () => {
  const limiter = {
    reserve: async () => { throw new RateLimitError("user", 10, "limite"); },
    release: async () => {}
  };

  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { uid: "uid-1" },
      { ...okDeps, limiter }
    ),
    error => error.code === "resource-exhausted"
      && error.details?.scope === "user"
      && error.details?.limit === 10
  );
});

test("cota do app vira resource-exhausted com scope app", async () => {
  const limiter = {
    reserve: async () => { throw new RateLimitError("app", 500, "cota"); },
    release: async () => {}
  };

  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { uid: "uid-1" },
      { ...okDeps, limiter }
    ),
    error => error.code === "resource-exhausted"
      && error.details?.scope === "app"
      && error.details?.limit === 500
  );
});

test("falha do gemini devolve o credito", async () => {
  let released = null;
  const limiter = {
    reserve: async () => {},
    release: async uid => { released = uid; }
  };

  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { uid: "uid-1" },
      { ...okDeps, limiter, adapt: async () => { throw new Error("gemini fora"); } }
    )
  );

  assert.equal(released, "uid-1");
});

test("sucesso nao devolve credito", async () => {
  let released = null;
  const limiter = {
    reserve: async () => {},
    release: async uid => { released = uid; }
  };

  await handleAdaptRecipe(
    { payload: JSON.stringify({ input_text: "2 ovos" }) },
    { uid: "uid-1" },
    { ...okDeps, limiter }
  );

  assert.equal(released, null);
});

test("falha do firestore nao impede a adaptacao", async () => {
  const limiter = {
    reserve: async () => { throw new Error("firestore indisponivel"); },
    release: async () => {}
  };

  const result = await handleAdaptRecipe(
    { payload: JSON.stringify({ input_text: "2 ovos" }) },
    { uid: "uid-1" },
    { ...okDeps, limiter }
  );

  assert.ok(result.payload);
});
```

- [ ] **Step 2: Rodar para ver falhar**

Run: `npm test --prefix functions`
Expected: FAIL nos casos novos — a assinatura de dois parametros ignora o contexto e nada recusa por falta de `uid`.

- [ ] **Step 3: Implementar**

Substituir `functions/src/handler.mjs` por:

```javascript
import { HttpsError } from "firebase-functions/v2/https";

import { RateLimitError } from "./rateLimiter.mjs";

export async function handleAdaptRecipe(data, context, deps) {
  if (!context?.uid) {
    throw new HttpsError("unauthenticated", "Sessao obrigatoria.");
  }

  const request = parsePayload(data);

  if (!request.input_text || typeof request.input_text !== "string") {
    throw new HttpsError("invalid-argument", "input_text e obrigatorio.");
  }

  if (request.input_text.length > deps.maxInputChars) {
    throw new HttpsError("invalid-argument", "Texto da receita acima do limite.", {
      limit: deps.maxInputChars
    });
  }

  await reserve(deps.limiter, context.uid);

  let recipe;
  try {
    recipe = await deps.adapt(request);
  } catch (error) {
    // O detalhe do Gemini pode conter id de projeto e nome de modelo; fica so no log.
    console.error("Falha ao adaptar receita:", error);
    await releaseQuietly(deps.limiter, context.uid);
    throw new HttpsError(codeForAdaptError(error), "Nao foi possivel adaptar a receita agora.");
  }

  const errors = deps.validate(recipe);
  if (errors.length > 0) {
    console.error("Resposta fora do contrato:", errors);
    await releaseQuietly(deps.limiter, context.uid);
    throw new HttpsError("internal", "Resposta da IA fora do contrato.");
  }

  return { payload: JSON.stringify(recipe) };
}

async function reserve(limiter, uid) {
  try {
    await limiter.reserve(uid);
  } catch (error) {
    if (error instanceof RateLimitError) {
      throw new HttpsError("resource-exhausted", error.message, {
        scope: error.scope,
        limit: error.limit
      });
    }
    // Uma indisponibilidade do contador nao pode derrubar o app inteiro.
    console.error("Falha ao contabilizar uso:", error);
  }
}

async function releaseQuietly(limiter, uid) {
  try {
    await limiter.release(uid);
  } catch (error) {
    console.error("Falha ao devolver credito:", error);
  }
}

function parsePayload(data) {
  if (!data || typeof data.payload !== "string") {
    throw new HttpsError("invalid-argument", "payload e obrigatorio.");
  }
  try {
    const parsed = JSON.parse(data.payload);
    if (parsed === null || typeof parsed !== "object" || Array.isArray(parsed)) {
      throw new HttpsError("invalid-argument", "payload deve ser um objeto JSON.");
    }
    return parsed;
  } catch (error) {
    if (error instanceof HttpsError) throw error;
    throw new HttpsError("invalid-argument", "payload nao e um JSON valido.");
  }
}

function codeForAdaptError(error) {
  const message = error?.message ?? "";
  if (/GEMINI_API_KEY/.test(message)) return "internal";
  return "unavailable";
}
```

- [ ] **Step 4: Rodar os testes**

Run: `npm test --prefix functions`
Expected: 38 testes passando (30 anteriores + 8 novos).

- [ ] **Step 5: Habilitar o Firestore no projeto**

Firebase Console > Firestore Database > Criar banco de dados > modo de producao > regiao `southamerica-east1`.

As regras padrao do modo de producao negam acesso de clientes, que e o desejado: quem escreve e o Admin SDK dentro da Function, que passa por cima das regras. Nenhum cliente precisa ler ou escrever em `rate_limits`.

- [ ] **Step 6: Escrever o teste da resolucao de limites**

Um valor invalido no Remote Config — texto onde se espera numero, zero, negativo — zeraria
o limite e bloquearia todo mundo. A leitura precisa validar o que recebe.

Criar `functions/test/limits.test.mjs`:

```javascript
import test from "node:test";
import assert from "node:assert/strict";

import { resolveLimits } from "../src/limits.mjs";

const fallback = { perUser: 10, perApp: 500 };

test("usa os valores do template quando validos", () => {
  const limits = resolveLimits({ max_per_user: 25, max_per_app: 900 }, fallback);

  assert.deepEqual(limits, { perUser: 25, perApp: 900 });
});

test("cai no fallback quando o template esta vazio", () => {
  assert.deepEqual(resolveLimits({}, fallback), fallback);
});

test("cai no fallback quando o template e nulo", () => {
  assert.deepEqual(resolveLimits(null, fallback), fallback);
});

test("ignora valor nao numerico", () => {
  const limits = resolveLimits({ max_per_user: "quinze", max_per_app: 900 }, fallback);

  assert.equal(limits.perUser, 10);
  assert.equal(limits.perApp, 900);
});

test("ignora zero e negativo", () => {
  const limits = resolveLimits({ max_per_user: 0, max_per_app: -5 }, fallback);

  assert.deepEqual(limits, fallback);
});

test("ignora valor fracionario", () => {
  assert.equal(resolveLimits({ max_per_user: 7.5 }, fallback).perUser, 10);
});
```

- [ ] **Step 7: Rodar para ver falhar**

Run: `npm test --prefix functions`
Expected: FAIL com `Cannot find module ../src/limits.mjs`.

- [ ] **Step 8: Implementar a resolucao**

Criar `functions/src/limits.mjs`:

```javascript
export function resolveLimits(values, fallback) {
  return {
    perUser: positiveInt(values?.max_per_user) ?? fallback.perUser,
    perApp: positiveInt(values?.max_per_app) ?? fallback.perApp
  };
}

function positiveInt(value) {
  return Number.isInteger(value) && value > 0 ? value : null;
}
```

- [ ] **Step 9: Rodar os testes**

Run: `npm test --prefix functions`
Expected: 44 testes passando (38 anteriores + 6 novos).

- [ ] **Step 10: Criar os parametros no Remote Config**

Firebase Console > Remote Config > Criar configuracao. Dois parametros, ambos do tipo
numero:

| Parametro | Valor |
| --- | --- |
| `max_per_user` | 10 |
| `max_per_app` | 500 |

Publique as alteracoes. Sem publicar, o template servido continua vazio e a Function usa o
fallback — o que funciona, mas nao e o que se quer verificar aqui.

- [ ] **Step 11: Ligar tudo na Function**

Substituir `functions/index.mjs` por:

```javascript
import { onCall } from "firebase-functions/v2/https";
import { defineSecret, defineString, defineInt } from "firebase-functions/params";
import { initializeApp } from "firebase-admin/app";
import { getFirestore } from "firebase-admin/firestore";
import { getRemoteConfig } from "firebase-admin/remote-config";

import { adaptRecipeWithGemini } from "./src/gemini.mjs";
import { validateRecipeContract } from "./src/schema.mjs";
import { handleAdaptRecipe } from "./src/handler.mjs";
import { createRateLimiter } from "./src/rateLimiter.mjs";
import { resolveLimits } from "./src/limits.mjs";

const geminiApiKey = defineSecret("GEMINI_API_KEY");
const geminiModels = defineString("GEMINI_MODELS", { default: "gemini-3.6-flash" });
const maxPerUser = defineInt("MAX_ADAPTATIONS_PER_USER", { default: 10 });
const maxPerApp = defineInt("MAX_ADAPTATIONS_PER_APP", { default: 500 });
const maxInputChars = defineInt("MAX_INPUT_CHARS", { default: 8000 });

initializeApp();
const db = getFirestore();
const collection = db.collection("rate_limits");

export const adaptRecipe = onCall(
  {
    region: "southamerica-east1",
    enforceAppCheck: true,
    secrets: [geminiApiKey],
    timeoutSeconds: 120,
    memory: "512MiB",
    maxInstances: 10
  },
  async request => {
    // gemini.mjs le a configuracao de process.env global, e o valor do secret
    // so resolve em runtime; por isso a atribuicao fica dentro do handler.
    process.env.GEMINI_API_KEY = geminiApiKey.value();
    process.env.GEMINI_MODELS = geminiModels.value();

    const fallback = { perUser: maxPerUser.value(), perApp: maxPerApp.value() };
    const limits = resolveLimits(await remoteValues(), fallback);

    const limiter = createRateLimiter({
      runTransaction: fn => db.runTransaction(tx => fn({
        get: ref => tx.get(ref),
        set: (ref, value) => tx.set(ref, value)
      })),
      docRef: id => collection.doc(id),
      limits,
      now: () => new Date()
    });

    return handleAdaptRecipe(
      request.data,
      { uid: request.auth?.uid },
      {
        adapt: adaptRecipeWithGemini,
        validate: validateRecipeContract,
        limiter,
        maxInputChars: maxInputChars.value()
      }
    );
  }
);

async function remoteValues() {
  try {
    const template = await getRemoteConfig().getServerTemplate();
    const config = template.evaluate();
    return {
      max_per_user: config.getNumber("max_per_user"),
      max_per_app: config.getNumber("max_per_app")
    };
  } catch (error) {
    // Uma indisponibilidade de configuracao nao pode deixar a Function sem limite.
    console.error("remote_config_fallback", error);
    return null;
  }
}
```

`getServerTemplate()` e chamado por invocacao. O Admin SDK mantem o template em memoria na
instancia, entao a busca pela rede acontece na primeira chamada de cada instancia fria, nao
em todas. Com `maxInstances: 10` isso e no maximo dez buscas por ciclo de vida das
instancias.

`config.getNumber()` devolve `0` quando o parametro nao existe no template — e por isso que
`resolveLimits` trata zero como invalido e cai no fallback.

- [ ] **Step 12: Verificar a sintaxe**

Run: `npm run check --prefix functions`
Expected: exit 0.

- [ ] **Step 13: Deploy**

```bash
firebase deploy --only functions
```

Expected: `Deploy complete!`

- [ ] **Step 14: Verificar no dispositivo**

Com o app debug instalado (Task 3), adapte uma receita. Depois:

```bash
firebase functions:log --only adaptRecipe | grep gemini_usage | tail -3
```

Expected: uma linha com `input_tokens`, `output_tokens` e `input_chars` reais — os primeiros numeros de custo do projeto.

No Firestore, a colecao `rate_limits` deve ter um documento `_app` e um com o UID anonimo, ambos com `count: 1`.

- [ ] **Step 15: Verificar o limite na pratica**

Adapte 10 receitas seguidas no app. Na decima primeira, o app deve falhar. Ate a Task 6 a mensagem ainda sera a generica; o que se verifica aqui e o log:

```bash
firebase functions:log --only adaptRecipe | tail -5
```

Expected: a decima primeira chamada rejeitada, e `rate_limits/{uid}.count` parado em 10.

- [ ] **Step 16: Verificar que o Remote Config manda de verdade**

No console, mude `max_per_user` para 3 e publique. Sem redeploy, adapte 4 receitas no app.

Expected: a quarta e recusada. Se ela passar, o template nao esta sendo lido — confira o
log da Function por `remote_config_fallback`.

Devolva o valor para 10 e publique de novo.

- [ ] **Step 17: Commit**

```bash
git add functions/src/handler.mjs functions/src/limits.mjs functions/index.mjs \
  functions/test/handler.test.mjs functions/test/limits.test.mjs
git commit -m "Enforce per-install and app-wide daily limits

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 6: Mensagens no app

O cliente hoje colapsa toda falha numa string. Esta task faz ele ler o codigo e o `scope` que a Function devolve, e acrescenta o limite de entrada no lado do app, onde ele avisa antes de consumir uma adaptacao.

**Files:**
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/model/RecipeAiModels.kt` (`RecipeAiResult`)
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClient.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/client/CallableInvoker.kt` (tipo `CallableException`)
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/client/FirebaseCallableInvoker.kt` (traducao da excecao)
- Create: `app/src/main/java/br/com/receitanamedida/core/ai/client/CallableErrorMapping.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModel.kt` (enum e tratamento)
- Modify: `app/src/main/java/br/com/receitanamedida/MainActivity.kt:1123-1128` (`messageRes`)
- Modify: `app/src/main/res/values/strings.xml`, `values-en`, `values-es`, `values-pt`
- Test: `app/src/test/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClientTest.kt`

**Interfaces:**
- Consumes: `RecipeAiResult.Failure` e `CallableInvoker` existentes.
- Produces: `RecipeAiFailureReason` (enum com `DailyLimitReached`, `AppQuotaReached`, `InputTooLong`, `Unknown`), `RecipeAiResult.Failure(message, reason, cause)` e `CallableException(code: String, details: Map<*, *>?)`.

- [ ] **Step 1: Escrever os testes que falham**

Em `app/src/test/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClientTest.kt`, acrescentar:

```kotlin
    @Test
    fun `mapeia limite da instalacao`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { throw CallableException("resource-exhausted", mapOf("scope" to "user", "limit" to 10)) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Failure).reason)
            .isEqualTo(RecipeAiFailureReason.DailyLimitReached(10))
    }

    @Test
    fun `mapeia cota do app`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { throw CallableException("resource-exhausted", mapOf("scope" to "app", "limit" to 500)) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Failure).reason)
            .isEqualTo(RecipeAiFailureReason.AppQuotaReached(500))
    }

    @Test
    fun `erro desconhecido continua sendo Unknown`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { throw IllegalStateException("qualquer coisa") },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Failure).reason)
            .isEqualTo(RecipeAiFailureReason.Unknown)
    }
```

`CallableException` e um tipo de producao criado no Step 3: a fronteira de transporte traduz a excecao do Firebase para ele, de modo que o cliente nunca conhece `FirebaseFunctionsException` e o teste consegue construir a falha sem o SDK.

- [ ] **Step 2: Rodar para ver falhar**

Run: `./gradlew :app:testDebugUnitTest --tests "*FunctionsRecipeAiClientTest*"`
Expected: FAIL na compilacao, `Unresolved reference: RecipeAiFailureReason`.

- [ ] **Step 3: Criar o motivo da falha e mapear os erros**

Em `app/src/main/java/br/com/receitanamedida/core/ai/model/RecipeAiModels.kt`, acrescentar o enum e trocar o `Failure`:

```kotlin
sealed interface RecipeAiFailureReason {
    data class DailyLimitReached(val limit: Int) : RecipeAiFailureReason
    data class AppQuotaReached(val limit: Int) : RecipeAiFailureReason
    data class InputTooLong(val limit: Int) : RecipeAiFailureReason
    data object Unknown : RecipeAiFailureReason
}

sealed interface RecipeAiResult {
    data class Success(val recipe: AdaptedRecipe) : RecipeAiResult
    data class Failure(
        val message: String,
        val reason: RecipeAiFailureReason = RecipeAiFailureReason.Unknown,
        val cause: Throwable? = null,
    ) : RecipeAiResult
}
```

Atencao: `Failure` ja e construido em outros pontos com `Failure(mensagem)` e `Failure(mensagem, causa)`. A segunda forma passa a atribuir a causa ao parametro errado. Rode `grep -rn "RecipeAiResult.Failure(" app/src --include="*.kt"` e ajuste cada chamada de dois argumentos para nomear o parametro: `RecipeAiResult.Failure(mensagem, cause = erro)`.

Em `app/src/main/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClient.kt`:

```kotlin
package br.com.receitanamedida.core.ai.client

import br.com.receitanamedida.core.ai.model.RecipeAiFailureReason
import br.com.receitanamedida.core.ai.model.RecipeAiJsonParser
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FunctionsRecipeAiClient(
    private val invoker: CallableInvoker,
    private val validator: StructuredRecipeValidator,
) : RecipeAiClient {
    override suspend fun adaptRecipe(request: RecipeAiRequest): RecipeAiResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val body = invoker.call(RecipeAiJsonParser.requestJson(request))
                val recipe = RecipeAiJsonParser.parse(body)
                val errors = validator.validate(recipe)
                if (errors.isEmpty()) {
                    RecipeAiResult.Success(recipe)
                } else {
                    RecipeAiResult.Failure(errors.joinToString())
                }
            }.getOrElse { error ->
                RecipeAiResult.Failure(
                    message = "Nao foi possivel adaptar a receita.",
                    reason = error.toFailureReason(),
                    cause = error,
                )
            }
        }
}
```

Em `app/src/main/java/br/com/receitanamedida/core/ai/client/CallableInvoker.kt`, acrescentar o tipo de falha do transporte, ao lado da interface que ja existe:

```kotlin
class CallableException(
    val code: String,
    val details: Map<*, *>?,
) : Exception(code)
```

Criar `app/src/main/java/br/com/receitanamedida/core/ai/client/CallableErrorMapping.kt`:

```kotlin
package br.com.receitanamedida.core.ai.client

import br.com.receitanamedida.core.ai.model.RecipeAiFailureReason

fun Throwable.toFailureReason(): RecipeAiFailureReason {
    val failure = this as? CallableException ?: return RecipeAiFailureReason.Unknown
    val limit = (failure.details?.get("limit") as? Number)?.toInt() ?: return RecipeAiFailureReason.Unknown
    return when {
        failure.code == "resource-exhausted" && failure.details?.get("scope") == "user" ->
            RecipeAiFailureReason.DailyLimitReached(limit)
        failure.code == "resource-exhausted" && failure.details?.get("scope") == "app" ->
            RecipeAiFailureReason.AppQuotaReached(limit)
        failure.code == "invalid-argument" -> RecipeAiFailureReason.InputTooLong(limit)
        else -> RecipeAiFailureReason.Unknown
    }
}
```

Em `app/src/main/java/br/com/receitanamedida/core/ai/client/FirebaseCallableInvoker.kt`, envolver a chamada para traduzir a excecao do SDK no tipo do dominio. O corpo de `call` passa a ser:

```kotlin
    override suspend fun call(payload: String): String {
        // A Function exige request.auth; garantir a sessao aqui evita a corrida
        // de uma primeira chamada disparada antes do login anonimo terminar.
        authenticator.ensureSignedIn()

        val result = try {
            functions
                .getHttpsCallable("adaptRecipe")
                .call(mapOf("payload" to payload))
                .await()
        } catch (error: FirebaseFunctionsException) {
            // Traduzir aqui mantem o SDK do Firebase restrito a fronteira de transporte.
            throw CallableException(
                code = error.code.name.lowercase().replace('_', '-'),
                details = error.details as? Map<*, *>,
            )
        }

        @Suppress("UNCHECKED_CAST")
        val data = result.data as? Map<String, Any?>
            ?: error("Resposta da function em formato inesperado.")
        return data["payload"] as? String
            ?: error("Resposta da function sem payload.")
    }
```

Acrescente o import de `com.google.firebase.functions.FirebaseFunctionsException`.

- [ ] **Step 4: Rodar os testes do cliente**

Run: `./gradlew :app:testDebugUnitTest --tests "*FunctionsRecipeAiClientTest*"`
Expected: 7 testes passando (4 anteriores + 3 novos).

- [ ] **Step 5: Acrescentar os casos ao enum de erro da UI**

Em `app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModel.kt`, linha 359, o `enum class` vira uma `sealed interface`, porque tres dos casos passam a carregar o limite aplicado:

```kotlin
sealed interface RecipeAiError {
    data object EmptyRecipeInput : RecipeAiError
    data object EmptyQuickInput : RecipeAiError
    data object EmptyTargetUnit : RecipeAiError
    data object RequestFailed : RecipeAiError
    data class DailyLimitReached(val limit: Int) : RecipeAiError
    data class AppQuotaReached(val limit: Int) : RecipeAiError
    data class InputTooLong(val limit: Int) : RecipeAiError
}
```

- [ ] **Step 6: Traduzir o motivo em erro de UI**

No mesmo arquivo, os dois blocos `is RecipeAiResult.Failure -> mutableState.update { ... }` (por volta das linhas 199 e 251) passam a usar o motivo. Substituir `error = RecipeAiError.RequestFailed` por `error = result.reason.toUiError()` nos dois pontos, atentando para o nome da variavel do `when` em cada bloco.

E acrescentar ao final do arquivo:

```kotlin
private fun RecipeAiFailureReason.toUiError(): RecipeAiError = when (this) {
    is RecipeAiFailureReason.DailyLimitReached -> RecipeAiError.DailyLimitReached(limit)
    is RecipeAiFailureReason.AppQuotaReached -> RecipeAiError.AppQuotaReached(limit)
    is RecipeAiFailureReason.InputTooLong -> RecipeAiError.InputTooLong(limit)
    RecipeAiFailureReason.Unknown -> RecipeAiError.RequestFailed
}
```

Acrescente o import de `RecipeAiFailureReason` no topo.

Como `RecipeAiError` deixou de ser `enum`, confira que nada dependia disso:

Run: `grep -rn "RecipeAiError\." app/src --include="*.kt"`

Usos como `RecipeAiError.RequestFailed` continuam validos com `data object`. Qualquer uso de
`.values()`, `.ordinal`, `.name` ou `valueOf` precisa ser reescrito.

- [ ] **Step 7: Validar o tamanho antes de enviar**

No mesmo `RecipeAiViewModel.kt`, no inicio da funcao que dispara a adaptacao de receita (onde hoje esta a checagem que gera `EmptyRecipeInput`, por volta da linha 164), acrescentar logo depois dela:

```kotlin
        if (state.recipeInput.length > MAX_INPUT_CHARS) {
            mutableState.update { it.copy(error = RecipeAiError.InputTooLong(MAX_INPUT_CHARS)) }
            return
        }
```

Use o nome real do campo de entrada conforme o codigo existente na funcao. E declarar no topo do arquivo, fora da classe:

```kotlin
// Espelha MAX_INPUT_CHARS da Function, que e a autoridade; validar aqui evita consumir uma
// adaptacao do usuario com uma entrada que sera recusada de qualquer forma.
private const val MAX_INPUT_CHARS = 8000
```

- [ ] **Step 8: Mapear para o texto da mensagem**

`messageRes()` devolve um id de recurso, o que nao basta para os casos novos: eles precisam
interpolar o limite. Substitua a funcao da linha 1123 por uma que ja devolva o texto:

```kotlin
@Composable
private fun RecipeAiError.message(): String = when (this) {
    RecipeAiError.EmptyRecipeInput -> stringResource(R.string.error_empty_recipe_input)
    RecipeAiError.EmptyQuickInput -> stringResource(R.string.error_empty_quick_input)
    RecipeAiError.EmptyTargetUnit -> stringResource(R.string.error_empty_target_unit)
    RecipeAiError.RequestFailed -> stringResource(R.string.error_ai_request_failed)
    is RecipeAiError.DailyLimitReached -> stringResource(R.string.error_daily_limit_reached, limit)
    is RecipeAiError.AppQuotaReached -> stringResource(R.string.error_app_quota_reached)
    is RecipeAiError.InputTooLong -> stringResource(R.string.error_input_too_long, limit)
}
```

A mensagem da cota do app nao interpola numero: dizer ao usuario que o aplicativo bateu em
500 nao o ajuda em nada, e expoe um detalhe de operacao.

Run: `grep -n "messageRes()" app/src/main/java/br/com/receitanamedida/MainActivity.kt`

Cada chamada precisa passar a usar `message()`. Como a nova funcao ja devolve `String` e e
`@Composable`, remova o `stringResource(...)` que envolvia a chamada antiga em cada ponto de
uso.

- [ ] **Step 9: Escrever as strings nos quatro idiomas**

Em `app/src/main/res/values/strings.xml` e em `values-pt/strings.xml`, junto das outras `error_`:

```xml
    <string name="error_daily_limit_reached">Você já adaptou %1$d receitas hoje. Volte amanhã para continuar.</string>
    <string name="error_app_quota_reached">O aplicativo atingiu o limite de receitas de hoje. Tente novamente amanhã.</string>
    <string name="error_input_too_long">A receita é muito longa. Envie um texto com até %1$d caracteres.</string>
```

Em `app/src/main/res/values-en/strings.xml`:

```xml
    <string name="error_daily_limit_reached">You have adapted %1$d recipes today. Come back tomorrow to continue.</string>
    <string name="error_app_quota_reached">The app reached today\'s recipe limit. Please try again tomorrow.</string>
    <string name="error_input_too_long">This recipe is too long. Send a text with up to %1$d characters.</string>
```

Em `app/src/main/res/values-es/strings.xml`:

```xml
    <string name="error_daily_limit_reached">Ya adaptaste %1$d recetas hoy. Vuelve mañana para continuar.</string>
    <string name="error_app_quota_reached">La aplicación alcanzó el límite de recetas de hoy. Inténtalo de nuevo mañana.</string>
    <string name="error_input_too_long">La receta es demasiado larga. Envía un texto con hasta %1$d caracteres.</string>
```

A mensagem da cota do app diz "o aplicativo", nao "você": quem nao gastou a propria cota nao pode ser levado a pensar que gastou.

Os limites mudam em tempo de execucao pelo Remote Config, entao o numero vem por `%1$d` e
nunca fixo no texto. Uma string com "10" escrito passaria a mentir no instante em que o
valor mudasse.

- [ ] **Step 10: Compilar e rodar tudo**

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

Expected: `BUILD SUCCESSFUL`, sem regressao.

- [ ] **Step 11: Verificar no dispositivo**

```bash
./gradlew :app:installDebug
```

Cole um texto com mais de 8.000 caracteres e tente adaptar. Expected: a mensagem de receita muito longa aparece **sem** chamada de rede — confirme que nenhuma invocacao nova surge em `firebase functions:log --only adaptRecipe`.

Depois, adapte receitas ate passar do limite do dia. Expected: a mensagem de limite diario,
com o numero que a Function informou, e nao a generica.

Para verificar que o numero acompanha a configuracao, mude `max_per_user` no Remote Config
para 3, publique, limpe os dados do app para comecar com um UID novo, e adapte 4 receitas.
Expected: a mensagem diz 3, nao 10. Devolva o valor para 10 depois.

- [ ] **Step 12: Commit**

```bash
git add app/src/main/java/br/com/receitanamedida/core/ai/ \
  app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModel.kt \
  app/src/main/java/br/com/receitanamedida/MainActivity.kt \
  app/src/main/res/values/strings.xml \
  app/src/main/res/values-en/strings.xml \
  app/src/main/res/values-es/strings.xml \
  app/src/main/res/values-pt/strings.xml \
  app/src/test/java/br/com/receitanamedida/core/ai/client/
git commit -m "Tell the user which limit they hit

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```
