# Feedback de Limites e Falhas - Plano de Implementacao

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Nenhuma acao importante falha silenciosamente, a espera normal e legivel como espera, e os limites aparecem antes da acao apenas para quem eles afetam.

**Architecture:** O servidor passa a informar o saldo diario junto da resposta. No app, a decisao de exibicao vira funcao pura, testavel sem interface, e os Composables apenas formatam o que recebem. A verificacao de conectividade entra por interface fina, no mesmo padrao que o projeto ja usa para o transporte do callable e a autenticacao anonima.

**Tech Stack:** Node 22, firebase-functions v2, Kotlin, Compose, Hilt.

## Global Constraints

- Branch de trabalho: `feedback-limites-ui`, ja criada e ativa.
- Envelope do callable: entrada `{ payload }`, saida `{ payload, remaining }`. O contrato `recipe-ai-v1` dentro de `payload` nao muda.
- `remaining` e o saldo **do usuario**, nunca o do app. O teto global nao e exposto ao cliente.
- `remaining` vem nulo quando a contagem nao pode ser lida; nesse caso a interface nao mostra nada.
- Contador de caracteres aparece a partir de **75% do limite**, derivado do limite e nunca um numero proprio.
- Botao de adaptar desabilitado em duas situacoes: campo vazio, e entrada acima do limite. O bloqueio por tamanho exige que o aviso esteja visivel junto.
- Aviso de saldo baixo quando `remaining` for **2 ou menos**, junto ao resultado da adaptacao.
- Timeout do callable: **45 segundos**. Mensagem de espera prolongada apos **8 segundos**.
- Nenhum numero de limite fixo em `strings.xml`: os valores chegam por parametro.
- Quatro idiomas: `values`, `values-en`, `values-es`, `values-pt`. Strings de UI levam acentuacao normal; documentacao do projeto e escrita sem acentuacao.
- A decisao de exibicao fica fora dos Composables, em funcao pura testavel.
- O texto do aviso de saldo informa, nao sugere upgrade. Nao ha produto premium.
- Comentarios em codigo em portugues, so onde o "porque" nao e obvio.
- Mensagens de commit em ingles, terminando com `Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>`.
- O working tree contem mudancas de UI nao relacionadas (`MainActivity.kt`, `core/designsystem/`, PNGs em `drawable-nodpi/`). Nunca use `git add -A`, `git add .` ou `git commit -a`; adicione caminhos explicitamente e confira com `git show --stat HEAD`.

---

### Task 1: O servidor informa o saldo

O app nao tem como saber quantas adaptacoes restam — esse numero vive no Firestore. Esta task faz a Function devolve-lo junto da resposta.

**Files:**
- Modify: `functions/src/rateLimiter.mjs`
- Modify: `functions/src/handler.mjs`
- Test: `functions/test/rateLimiter.test.mjs`, `functions/test/handler.test.mjs`

**Interfaces:**
- Consumes: `createRateLimiter({ runTransaction, docRef, limits, now })` com `reserve(uid)` e `release(uid)`; `handleAdaptRecipe(data, context, deps)`.
- Produces: `reserve(uid)` passa a devolver `{ remaining }`, onde `remaining` e quantas adaptacoes o usuario ainda pode fazer hoje depois desta. `handleAdaptRecipe` passa a devolver `{ payload, remaining }`, com `remaining` nulo quando a contagem falhou.

- [ ] **Step 1: Confirmar o estado atual**

Run: `npm test --prefix functions`
Expected: 49 testes passando. Se falhar aqui, pare: o problema e anterior a este plano.

- [ ] **Step 2: Escrever os testes do limitador**

Em `functions/test/rateLimiter.test.mjs`, acrescentar:

```javascript
test("reserve devolve quantas restam depois desta", async () => {
  const store = fakeStore({ "uid-1": { day: "2026-09-16", count: 3 } });
  const limiter = createRateLimiter({ ...store, limits, now });

  const result = await limiter.reserve("uid-1");

  assert.equal(result.remaining, 6);
});

test("reserve devolve zero na ultima permitida", async () => {
  const store = fakeStore({ "uid-1": { day: "2026-09-16", count: 9 } });
  const limiter = createRateLimiter({ ...store, limits, now });

  const result = await limiter.reserve("uid-1");

  assert.equal(result.remaining, 0);
});

test("reserve devolve o saldo cheio menos um no primeiro uso do dia", async () => {
  const store = fakeStore();
  const limiter = createRateLimiter({ ...store, limits, now });

  const result = await limiter.reserve("uid-1");

  assert.equal(result.remaining, 9);
});
```

- [ ] **Step 3: Rodar para ver falhar**

Run: `npm test --prefix functions`
Expected: FAIL nos tres novos — `reserve` devolve `undefined` hoje.

- [ ] **Step 4: Fazer o reserve devolver o saldo**

Em `functions/src/rateLimiter.mjs`, dentro de `createRateLimiter`, o metodo `reserve` passa a capturar o valor e devolve-lo. A transacao ja calcula `userNext`; guarde-o numa variavel do escopo de `reserve` e devolva depois que a transacao concluir:

```javascript
    async reserve(uid) {
      const day = dayKey(now(), timeZone);
      let userNext = 0;

      await runTransaction(async tx => {
        const { appDoc, userDoc } = await loadDocuments(tx, uid, docRef);

        const appNext = nextCount(appDoc, day);
        if (appNext > limits.perApp) {
          throw new RateLimitError("app", limits.perApp, "Cota diaria do app atingida.");
        }

        userNext = nextCount(userDoc, day);
        if (userNext > limits.perUser) {
          throw new RateLimitError("user", limits.perUser, "Limite diario da instalacao atingido.");
        }

        tx.set(docRef(APP_DOC_ID), { day, count: appNext });
        tx.set(docRef(uid), { day, count: userNext });
      });

      return { remaining: limits.perUser - userNext };
    },
```

- [ ] **Step 5: Rodar os testes do limitador**

Run: `npm test --prefix functions`
Expected: 52 passando.

- [ ] **Step 6: Escrever os testes do handler**

Em `functions/test/handler.test.mjs`, o `noopLimiter` hoje devolve `undefined` no `reserve`. Atualize-o e acrescente os casos:

```javascript
const noopLimiter = { reserve: async () => ({ remaining: 9 }), release: async () => {} };
```

```javascript
test("devolve o saldo junto da receita", async () => {
  const result = await handleAdaptRecipe(
    { payload: JSON.stringify({ input_text: "2 ovos" }) },
    { uid: "uid-1" },
    okDeps
  );

  assert.equal(result.remaining, 9);
});

test("saldo vem nulo quando a contagem falhou", async () => {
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
  assert.equal(result.remaining, null);
});
```

- [ ] **Step 7: Rodar para ver falhar**

Run: `npm test --prefix functions`
Expected: FAIL nos dois novos — `result.remaining` e `undefined`.

- [ ] **Step 8: Repassar o saldo no envelope**

Em `functions/src/handler.mjs`, a funcao `reserve` auxiliar hoje devolve um booleano dizendo se a reserva foi efetivada. Ela passa a devolver tambem o saldo:

```javascript
async function reserve(limiter, uid) {
  try {
    const result = await limiter.reserve(uid);
    return { reserved: true, remaining: result?.remaining ?? null };
  } catch (error) {
    if (error instanceof RateLimitError) {
      throw new HttpsError("resource-exhausted", error.message, {
        scope: error.scope,
        limit: error.limit
      });
    }
    const reason = isContentionError(error) ? "rate_limiter_contention" : "rate_limiter_unavailable";
    console.error(`${reason}: Falha ao contabilizar uso.`, error);
    return { reserved: false, remaining: null };
  }
}
```

No corpo de `handleAdaptRecipe`, a chamada e o retorno passam a ser:

```javascript
  const { reserved, remaining } = await reserve(deps.limiter, context.uid);
```

```javascript
  return { payload: JSON.stringify(recipe), remaining };
```

E o `if (reserved)` do caminho de falha do Gemini continua como esta.

- [ ] **Step 9: Rodar tudo**

Run: `npm test --prefix functions && npm run check --prefix functions`
Expected: 54 testes passando e exit 0.

- [ ] **Step 10: Commit**

```bash
git add functions/src/rateLimiter.mjs functions/src/handler.mjs \
  functions/test/rateLimiter.test.mjs functions/test/handler.test.mjs
git commit -m "Report the caller's remaining daily allowance

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 2: Timeout e deteccao de rede

Hoje uma chamada a um destino inalcancavel deixa a tela carregando por 70 segundos, o padrao do SDK, antes de qualquer mensagem. E sem `ACCESS_NETWORK_STATE` o app nao consegue nem perguntar se existe conexao.

**Files:**
- Modify: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/br/com/receitanamedida/core/ai/client/NetworkMonitor.kt`
- Create: `app/src/main/java/br/com/receitanamedida/core/ai/client/AndroidNetworkMonitor.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/client/FirebaseCallableInvoker.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/core/di/AiModule.kt`

**Interfaces:**
- Consumes: `CallableInvoker`, `FirebaseCallableInvoker(functions, authenticator)`, `CallableException(code, details)`.
- Produces: `fun interface NetworkMonitor { fun isOnline(): Boolean }` e `AndroidNetworkMonitor(context: Context) : NetworkMonitor`, consumidos pela Task 4.

- [ ] **Step 1: Declarar a permissao**

Em `app/src/main/AndroidManifest.xml`, ao lado da linha de `INTERNET`:

```xml
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

E uma permissao normal: nao e pedida ao usuario em tempo de execucao.

- [ ] **Step 2: Criar a interface**

`app/src/main/java/br/com/receitanamedida/core/ai/client/NetworkMonitor.kt`:

```kotlin
package br.com.receitanamedida.core.ai.client

fun interface NetworkMonitor {
    fun isOnline(): Boolean
}
```

- [ ] **Step 3: Criar a implementacao real**

`app/src/main/java/br/com/receitanamedida/core/ai/client/AndroidNetworkMonitor.kt`:

```kotlin
package br.com.receitanamedida.core.ai.client

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.core.content.getSystemService

class AndroidNetworkMonitor(
    private val context: Context,
) : NetworkMonitor {
    override fun isOnline(): Boolean {
        val manager = context.getSystemService<ConnectivityManager>() ?: return true
        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
```

Note o `?: return true` quando o servico nao existe: na duvida, deixa tentar. Um falso negativo aqui bloquearia o app inteiro sem motivo.

- [ ] **Step 4: Definir o timeout do callable**

Em `app/src/main/java/br/com/receitanamedida/core/ai/client/FirebaseCallableInvoker.kt`, a obtencao do callable passa a fixar o tempo limite. Substitua a linha que cria o callable por:

```kotlin
            functions
                .getHttpsCallable("adaptRecipe")
                .withTimeout(45, TimeUnit.SECONDS)
                .call(mapOf("payload" to payload))
                .await()
```

Acrescente o import `java.util.concurrent.TimeUnit`.

O numero vem de uma adaptacao real medida em 22 segundos, com folga para receitas maiores. A Function corta em 120, entao o cliente desistir antes evita esperar pelo pior caso do servidor.

- [ ] **Step 5: Prover o monitor no Hilt**

Em `app/src/main/java/br/com/receitanamedida/core/di/AiModule.kt`, acrescentar os imports:

```kotlin
import android.content.Context
import br.com.receitanamedida.core.ai.client.AndroidNetworkMonitor
import br.com.receitanamedida.core.ai.client.NetworkMonitor
import dagger.hilt.android.qualifiers.ApplicationContext
```

E o provider:

```kotlin
    @Provides
    @Singleton
    fun provideNetworkMonitor(
        @ApplicationContext context: Context,
    ): NetworkMonitor = AndroidNetworkMonitor(context)
```

- [ ] **Step 6: Compilar**

Run: `./gradlew :app:assembleDebug :app:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`. Leva alguns minutos; use timeout de 600000 ms.

- [ ] **Step 7: Commit**

```bash
git add app/src/main/AndroidManifest.xml \
  app/src/main/java/br/com/receitanamedida/core/ai/client/NetworkMonitor.kt \
  app/src/main/java/br/com/receitanamedida/core/ai/client/AndroidNetworkMonitor.kt \
  app/src/main/java/br/com/receitanamedida/core/ai/client/FirebaseCallableInvoker.kt \
  app/src/main/java/br/com/receitanamedida/core/di/AiModule.kt
git commit -m "Bound the wait and let the app check for a network

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 3: A logica de exibicao, pura e testavel

Quando mostrar o contador, quando bloquear o botao, quando avisar do saldo. Nada disso pertence a um Composable: fora dele, e testavel sem Robolectric e sem interface.

**Files:**
- Create: `app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeInputDisplay.kt`
- Test: `app/src/test/java/br/com/receitanamedida/feature/recipeai/RecipeInputDisplayTest.kt`

**Interfaces:**
- Consumes: nada.
- Produces, no objeto `RecipeInputDisplay`:
  - `shouldShowCounter(length: Int, limit: Int): Boolean`
  - `isOverLimit(length: Int, limit: Int): Boolean`
  - `canSubmit(length: Int, limit: Int): Boolean`
  - `shouldWarnLowBalance(remaining: Int?): Boolean`

  Consumidos pelas Tasks 4 e 5.

- [ ] **Step 1: Escrever os testes que falham**

Criar `app/src/test/java/br/com/receitanamedida/feature/recipeai/RecipeInputDisplayTest.kt`:

```kotlin
package br.com.receitanamedida.feature.recipeai

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RecipeInputDisplayTest {
    private val limit = 8000

    @Test
    fun `contador fica escondido abaixo de 75 por cento`() {
        assertThat(RecipeInputDisplay.shouldShowCounter(5999, limit)).isFalse()
    }

    @Test
    fun `contador aparece a partir de 75 por cento`() {
        assertThat(RecipeInputDisplay.shouldShowCounter(6000, limit)).isTrue()
    }

    @Test
    fun `o ponto de aparicao acompanha o limite`() {
        assertThat(RecipeInputDisplay.shouldShowCounter(3000, 4000)).isTrue()
        assertThat(RecipeInputDisplay.shouldShowCounter(2999, 4000)).isFalse()
    }

    @Test
    fun `exatamente no limite nao e excesso`() {
        assertThat(RecipeInputDisplay.isOverLimit(8000, limit)).isFalse()
        assertThat(RecipeInputDisplay.isOverLimit(8001, limit)).isTrue()
    }

    @Test
    fun `campo vazio nao permite enviar`() {
        assertThat(RecipeInputDisplay.canSubmit(0, limit)).isFalse()
    }

    @Test
    fun `entrada acima do limite nao permite enviar`() {
        assertThat(RecipeInputDisplay.canSubmit(8001, limit)).isFalse()
    }

    @Test
    fun `entrada dentro do limite permite enviar`() {
        assertThat(RecipeInputDisplay.canSubmit(1, limit)).isTrue()
        assertThat(RecipeInputDisplay.canSubmit(8000, limit)).isTrue()
    }

    @Test
    fun `sem saldo conhecido nao avisa`() {
        assertThat(RecipeInputDisplay.shouldWarnLowBalance(null)).isFalse()
    }

    @Test
    fun `avisa quando restam duas ou menos`() {
        assertThat(RecipeInputDisplay.shouldWarnLowBalance(2)).isTrue()
        assertThat(RecipeInputDisplay.shouldWarnLowBalance(0)).isTrue()
    }

    @Test
    fun `nao avisa com folga`() {
        assertThat(RecipeInputDisplay.shouldWarnLowBalance(3)).isFalse()
    }
}
```

- [ ] **Step 2: Rodar para ver falhar**

Run: `./gradlew :app:testDebugUnitTest --tests "*RecipeInputDisplayTest*"`
Expected: FAIL na compilacao, `Unresolved reference: RecipeInputDisplay`.

- [ ] **Step 3: Implementar**

Criar `app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeInputDisplay.kt`:

```kotlin
package br.com.receitanamedida.feature.recipeai

object RecipeInputDisplay {
    private const val COUNTER_THRESHOLD = 0.75
    private const val LOW_BALANCE = 2

    // Derivado do limite: mudar o limite move o ponto de aparicao junto.
    fun shouldShowCounter(length: Int, limit: Int): Boolean =
        length >= limit * COUNTER_THRESHOLD

    fun isOverLimit(length: Int, limit: Int): Boolean = length > limit

    fun canSubmit(length: Int, limit: Int): Boolean = length in 1..limit

    fun shouldWarnLowBalance(remaining: Int?): Boolean =
        remaining != null && remaining <= LOW_BALANCE
}
```

- [ ] **Step 4: Rodar para ver passar**

Run: `./gradlew :app:testDebugUnitTest --tests "*RecipeInputDisplayTest*"`
Expected: 10 testes passando.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeInputDisplay.kt \
  app/src/test/java/br/com/receitanamedida/feature/recipeai/RecipeInputDisplayTest.kt
git commit -m "Move the limit display decisions out of the composables

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 4: O estado da tela carrega o que a interface precisa

O saldo vem do servidor e precisa chegar a tela. O limite e o tamanho da entrada precisam estar no estado para a interface reagir sem duplicar numeros. E a espera prolongada precisa virar estado.

**Files:**
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/client/CallableInvoker.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/client/FirebaseCallableInvoker.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClient.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/core/ai/model/RecipeAiModels.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModel.kt`
- Test: `app/src/test/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClientTest.kt`

**Interfaces:**
- Consumes: `RecipeInputDisplay` da Task 3; `NetworkMonitor` da Task 2; `{ payload, remaining }` da Task 1.
- Produces: no estado da tela, `maxInputChars: Int`, `remainingToday: Int?` e `isWaitingLong: Boolean`; e `RecipeAiError.NoConnection`. Consumidos pela Task 5.

- [ ] **Step 1: Escrever o teste do saldo no cliente**

Em `app/src/test/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClientTest.kt`, acrescentar:

```kotlin
    @Test
    fun `propaga o saldo devolvido pela function`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { CallableResponse(payload = validRecipeJson(), remaining = 4) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Success).remaining).isEqualTo(4)
    }

    @Test
    fun `saldo ausente vira nulo`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { CallableResponse(payload = validRecipeJson(), remaining = null) },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat((result as RecipeAiResult.Success).remaining).isNull()
    }
```

Os testes existentes que devolvem `String` do invoker precisam passar a devolver `CallableResponse(payload = ...)`. Ajuste todos.

- [ ] **Step 2: Rodar para ver falhar**

Run: `./gradlew :app:testDebugUnitTest --tests "*FunctionsRecipeAiClientTest*"`
Expected: FAIL na compilacao, `Unresolved reference: CallableResponse`.

- [ ] **Step 3: O transporte passa a devolver saldo**

Em `app/src/main/java/br/com/receitanamedida/core/ai/client/CallableInvoker.kt`, acrescentar o tipo e mudar a interface:

```kotlin
data class CallableResponse(
    val payload: String,
    val remaining: Int? = null,
)

fun interface CallableInvoker {
    suspend fun call(payload: String): CallableResponse
}
```

`CallableException` permanece como esta.

Em `FirebaseCallableInvoker.kt`, o desembrulho passa a ler os dois campos:

```kotlin
        @Suppress("UNCHECKED_CAST")
        val data = result.data as? Map<String, Any?>
            ?: error("Resposta da function em formato inesperado.")
        val body = data["payload"] as? String
            ?: error("Resposta da function sem payload.")
        return CallableResponse(
            payload = body,
            remaining = (data["remaining"] as? Number)?.toInt(),
        )
```

O `as? Number` e proposital: o SDK desserializa numeros de JSON sem garantia do tipo Kotlin exato.

- [ ] **Step 4: O resultado carrega o saldo**

Em `app/src/main/java/br/com/receitanamedida/core/ai/model/RecipeAiModels.kt`:

```kotlin
sealed interface RecipeAiResult {
    data class Success(
        val recipe: AdaptedRecipe,
        val remaining: Int? = null,
    ) : RecipeAiResult
    data class Failure(
        val message: String,
        val reason: RecipeAiFailureReason = RecipeAiFailureReason.Unknown,
        val cause: Throwable? = null,
    ) : RecipeAiResult
}
```

Em `FunctionsRecipeAiClient.kt`, o corpo passa a usar a resposta:

```kotlin
                val response = invoker.call(RecipeAiJsonParser.requestJson(request))
                val recipe = RecipeAiJsonParser.parse(response.payload)
                val errors = validator.validate(recipe)
                if (errors.isEmpty()) {
                    RecipeAiResult.Success(recipe, response.remaining)
                } else {
                    RecipeAiResult.Failure(errors.joinToString())
                }
```

- [ ] **Step 5: Rodar os testes do cliente**

Run: `./gradlew :app:testDebugUnitTest --tests "*FunctionsRecipeAiClientTest*"`
Expected: 9 testes passando.

- [ ] **Step 6: Acrescentar o erro de conexao**

Em `app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModel.kt`, no `sealed interface RecipeAiError`, acrescentar:

```kotlin
    data object NoConnection : RecipeAiError
```

- [ ] **Step 7: Levar o que falta para o estado**

No mesmo arquivo, na data class de estado, acrescentar junto dos outros campos:

```kotlin
    val maxInputChars: Int = MAX_INPUT_CHARS,
    val remainingToday: Int? = null,
    val isWaitingLong: Boolean = false,
```

- [ ] **Step 8: Verificar a conexao antes de enviar**

Ainda no `RecipeAiViewModel`, o construtor passa a receber o monitor. Acrescente o parametro `private val networkMonitor: NetworkMonitor,` a lista de injecao e o import de `br.com.receitanamedida.core.ai.client.NetworkMonitor`.

Nas duas funcoes que disparam chamada — a de adaptar receita e a de converter item avulso — logo depois das validacoes de entrada existentes e antes de `mutableState.update { it.copy(isLoading = true...) }`, acrescentar:

```kotlin
        if (!networkMonitor.isOnline()) {
            mutableState.update { it.copy(error = RecipeAiError.NoConnection) }
            return
        }
```

- [ ] **Step 9: Marcar a espera prolongada**

No mesmo arquivo, dentro de cada uma das duas corrotinas que fazem a chamada, logo apos ligar o `isLoading`, iniciar um acompanhante que marca a espera longa:

```kotlin
            val longWaitJob = launch {
                delay(LONG_WAIT_MS)
                mutableState.update { it.copy(isWaitingLong = true) }
            }
```

E ao receber o resultado, antes de atualizar o estado final:

```kotlin
            longWaitJob.cancel()
```

O estado final de sucesso e de falha passa a incluir `isWaitingLong = false`. No sucesso, tambem `remainingToday = result.remaining`.

Declare no topo do arquivo, junto de `MAX_INPUT_CHARS`:

```kotlin
// Acima da duracao de uma resposta rapida, para nao piscar a mensagem em toda adaptacao.
private const val LONG_WAIT_MS = 8_000L
```

Acrescente os imports de `kotlinx.coroutines.delay` e `kotlinx.coroutines.launch` se ainda nao existirem.

- [ ] **Step 10: Compilar e rodar**

Run: `./gradlew :app:assembleDebug :app:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`. Se algum teste do ViewModel construir a classe diretamente, ele precisa passar um `NetworkMonitor` falso — use `NetworkMonitor { true }`.

- [ ] **Step 11: Commit**

```bash
git add app/src/main/java/br/com/receitanamedida/core/ai/ \
  app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModel.kt \
  app/src/test/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClientTest.kt
git commit -m "Carry the balance, the limit and the long wait into screen state

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 5: A interface

Contador ao lado de Colar e Limpar, botao bloqueado com aviso visivel, texto de espera prolongada e aviso de saldo junto ao resultado.

**Files:**
- Modify: `app/src/main/java/br/com/receitanamedida/MainActivity.kt`
- Modify: `app/src/main/res/values/strings.xml`, `values-en`, `values-es`, `values-pt`

**Interfaces:**
- Consumes: `RecipeInputDisplay` da Task 3; `maxInputChars`, `remainingToday`, `isWaitingLong` e `RecipeAiError.NoConnection` da Task 4.
- Produces: nada.

- [ ] **Step 1: Escrever as strings nos quatro idiomas**

Em `app/src/main/res/values/strings.xml` e em `values-pt/strings.xml`:

```xml
    <string name="adapt_input_counter">%1$d / %2$d</string>
    <string name="adapt_action_long_wait">Lendo sua receita...</string>
    <string name="error_no_connection">Sem conexão com a internet. Verifique sua rede e tente de novo.</string>
    <string name="adapt_remaining_notice">Restam %1$d adaptações hoje.</string>
    <string name="adapt_remaining_notice_last">Esta foi sua última adaptação de hoje.</string>
```

Em `values-en/strings.xml`:

```xml
    <string name="adapt_input_counter">%1$d / %2$d</string>
    <string name="adapt_action_long_wait">Reading your recipe…</string>
    <string name="error_no_connection">No internet connection. Check your network and try again.</string>
    <string name="adapt_remaining_notice">%1$d adaptations left today.</string>
    <string name="adapt_remaining_notice_last">That was your last adaptation for today.</string>
```

Em `values-es/strings.xml`:

```xml
    <string name="adapt_input_counter">%1$d / %2$d</string>
    <string name="adapt_action_long_wait">Leyendo tu receta…</string>
    <string name="error_no_connection">Sin conexión a internet. Revisa tu red e inténtalo de nuevo.</string>
    <string name="adapt_remaining_notice">Quedan %1$d adaptaciones hoy.</string>
    <string name="adapt_remaining_notice_last">Esta fue tu última adaptación de hoy.</string>
```

O texto informa e nao sugere upgrade: nao ha produto premium, e um aviso de saldo que empurra venda muda o que o limite significa.

- [ ] **Step 2: Mapear o erro novo para mensagem**

Em `app/src/main/java/br/com/receitanamedida/MainActivity.kt`, na funcao `message()` que converte `RecipeAiError` em texto, acrescentar a linha:

```kotlin
    RecipeAiError.NoConnection -> stringResource(R.string.error_no_connection)
```

- [ ] **Step 3: Acrescentar o contador a barra de acoes**

No mesmo arquivo, na `Row` que contem `RecipeEditorAction` de Colar e Limpar, depois dos dois botoes:

```kotlin
                Spacer(modifier = Modifier.weight(1f))
                if (RecipeInputDisplay.shouldShowCounter(state.recipeInput.length, state.maxInputChars)) {
                    Text(
                        text = stringResource(
                            R.string.adapt_input_counter,
                            state.recipeInput.length,
                            state.maxInputChars,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (RecipeInputDisplay.isOverLimit(state.recipeInput.length, state.maxInputChars)) {
                            MaterialTheme.colorScheme.error
                        } else {
                            ReceitaTheme.colors.onSurfaceMuted
                        },
                    )
                }
```

Acrescente os imports de `androidx.compose.foundation.layout.Spacer` e `br.com.receitanamedida.feature.recipeai.RecipeInputDisplay` se ainda nao existirem.

- [ ] **Step 4: Mostrar o aviso de receita longa demais**

Logo abaixo da `Row` das acoes, ainda dentro da mesma coluna:

```kotlin
            if (RecipeInputDisplay.isOverLimit(state.recipeInput.length, state.maxInputChars)) {
                Text(
                    text = stringResource(R.string.error_input_too_long, state.maxInputChars),
                    modifier = Modifier.padding(top = ReceitaSpacing.sm),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
```

Este aviso e condicao para o bloqueio do proximo step: um botao desabilitado sem explicacao ao lado e pior que um botao que falha.

- [ ] **Step 5: Bloquear o botao**

No `Surface` clicavel do botao de adaptar receita — o que hoje alterna entre `R.string.adapt_action` e `R.string.adapt_action_loading` — o `enabled` passa a considerar tambem a entrada:

```kotlin
                    enabled = !state.isLoading &&
                        RecipeInputDisplay.canSubmit(state.recipeInput.length, state.maxInputChars),
```

E a cor segue o mesmo criterio. Substitua as duas linhas de `color` e `contentColor` por:

```kotlin
                    color = if (state.isLoading || !RecipeInputDisplay.canSubmit(state.recipeInput.length, state.maxInputChars)) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        ReceitaTheme.colors.accent
                    },
                    contentColor = if (state.isLoading || !RecipeInputDisplay.canSubmit(state.recipeInput.length, state.maxInputChars)) {
                        ReceitaTheme.colors.onSurfaceMuted
                    } else {
                        ReceitaTheme.colors.onAccent
                    },
```

- [ ] **Step 6: Explicar a espera prolongada**

No mesmo botao, o texto passa a ter tres estados:

```kotlin
                        text = when {
                            state.isLoading && state.isWaitingLong ->
                                stringResource(R.string.adapt_action_long_wait)
                            state.isLoading -> stringResource(R.string.adapt_action_loading)
                            else -> stringResource(R.string.adapt_action)
                        },
```

- [ ] **Step 7: Avisar do saldo junto ao resultado**

Na tela de resultado, onde a receita adaptada e exibida, acrescentar antes do conteudo da receita:

```kotlin
                if (RecipeInputDisplay.shouldWarnLowBalance(state.remainingToday)) {
                    val remaining = state.remainingToday ?: 0
                    Text(
                        text = if (remaining == 0) {
                            stringResource(R.string.adapt_remaining_notice_last)
                        } else {
                            stringResource(R.string.adapt_remaining_notice, remaining)
                        },
                        modifier = Modifier.padding(bottom = ReceitaSpacing.md),
                        style = MaterialTheme.typography.bodySmall,
                        color = ReceitaTheme.colors.onSurfaceMuted,
                    )
                }
```

O ponto exato de insercao e o bloco que ja renderiza a receita adaptada; procure por `RecipePreparationBlock` ou pelo container que envolve os grupos de ingredientes, e coloque o aviso acima dele. Se houver dois pontos de exibicao de resultado, acrescente nos dois.

- [ ] **Step 8: Compilar e rodar**

Run: `./gradlew :app:assembleDebug :app:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`, sem regressao.

- [ ] **Step 9: Verificar no dispositivo**

```bash
./gradlew :app:installDebug
```

Quatro coisas para conferir:

1. Colar uma receita curta: nenhum contador aparece, botao habilitado.
2. Colar mais de 6.000 caracteres: contador aparece. Passar de 8.000: contador em vermelho, aviso abaixo do campo, botao bloqueado.
3. Ativar o modo aviao e tentar adaptar: mensagem de sem conexao, imediata.
4. Adaptar uma receita: a partir de 8 segundos o botao muda para o texto de espera.

- [ ] **Step 10: Commit**

```bash
git add app/src/main/java/br/com/receitanamedida/MainActivity.kt \
  app/src/main/res/values/strings.xml \
  app/src/main/res/values-en/strings.xml \
  app/src/main/res/values-es/strings.xml \
  app/src/main/res/values-pt/strings.xml
git commit -m "Show the limits before the action, not after

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 6: Auditoria dos caminhos silenciosos

O criterio da spec e comportamental: para cada caminho de falha conhecido, existe teste afirmando que o estado resultante tem erro preenchido e `isLoading` falso.

**Files:**
- Test: `app/src/test/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModelFailureTest.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModel.kt` (apenas se a auditoria encontrar caminho descoberto)

**Interfaces:**
- Consumes: tudo das tasks anteriores.
- Produces: nada.

- [ ] **Step 1: Mapear os caminhos de saida**

Run: `grep -n "isLoading = true" app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModel.kt`

Para cada ocorrencia, siga a corrotina correspondente e liste no relatorio todas as formas de sair dela: sucesso, falha do cliente, excecao lancada antes do `runCatching`. Anote quais terminam sem `error` preenchido ou sem `isLoading` voltar a falso.

O ponto de atencao sao excecoes fora do `runCatching` do cliente: uma falha na autenticacao anonima antes da chamada, ou um erro ao serializar o request.

- [ ] **Step 2: Escrever os testes que falham**

Criar `app/src/test/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModelFailureTest.kt`. Para cada caminho listado no Step 1, um teste que dispara a acao com um `RecipeAiClient` falso que produz aquela falha e afirma:

```kotlin
        assertThat(state.error).isNotNull()
        assertThat(state.isLoading).isFalse()
```

No minimo, cobrir: cliente devolve `Failure`, cliente lanca excecao, e ausencia de conexao.

Monte o ViewModel com dublês para as dependencias: `RecipeAiClient` falso, `NetworkMonitor { true }` ou `{ false }` conforme o caso. Siga o estilo dos testes existentes do projeto — nomes em português entre crases, Truth, `runTest`.

- [ ] **Step 3: Rodar para ver quais falham**

Run: `./gradlew :app:testDebugUnitTest --tests "*RecipeAiViewModelFailureTest*"`

Expected: os testes de caminhos ja cobertos passam; os de caminhos descobertos falham. **Se todos passarem de primeira, o codigo ja estava correto** — registre isso no relatorio e nao invente mudanca.

- [ ] **Step 4: Fechar os caminhos descobertos**

Para cada teste que falhou, o caminho precisa terminar com `error` preenchido e `isLoading` falso. O padrao a aplicar, dentro da corrotina que faz a chamada:

```kotlin
            try {
                when (val result = recipeAiClient.adaptRecipe(request)) {
                    // ... os ramos de sucesso e falha que ja existem
                }
            } catch (error: CancellationException) {
                // Cancelamento nao e falha: o estado sera descartado com o escopo.
                throw error
            } catch (error: Throwable) {
                mutableState.update {
                    it.copy(isLoading = false, isWaitingLong = false, error = RecipeAiError.RequestFailed)
                }
            } finally {
                longWaitJob.cancel()
            }
```

O `catch` de `CancellationException` precisa vir antes do generico: sem ele, sair da tela durante uma adaptacao seria registrado como erro. Acrescente o import de `kotlinx.coroutines.CancellationException`.

Mantenha `RequestFailed` quando a causa nao for identificavel — mensagem especifica por causa e o mapa de erros, que tem spec propria e vem depois.

- [ ] **Step 5: Rodar tudo**

Run: `./gradlew :app:assembleDebug :app:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`, todos passando.

- [ ] **Step 6: Commit**

```bash
git add app/src/test/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModelFailureTest.kt \
  app/src/main/java/br/com/receitanamedida/feature/recipeai/RecipeAiViewModel.kt
git commit -m "Prove that no failure path leaves the screen silent

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```
