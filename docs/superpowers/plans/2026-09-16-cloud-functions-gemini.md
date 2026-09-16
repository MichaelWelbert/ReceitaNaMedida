# Cloud Functions com Gemini - Plano de Implementacao

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Servir a adaptacao de receitas por uma Cloud Function v2 `onCall` protegida por App Check, mantendo prompt, schema e contrato `recipe-ai-v1` inalterados.

**Architecture:** `gemini.mjs` e `schema.mjs` sao movidos para `functions/src/` e viram fonte unica; `backend/src/server.mjs` sobrevive a transicao importando de la. A Function expoe `adaptRecipe` com um handler puro e testavel separado da borda Firebase. No Android, `FunctionsRecipeAiClient` entra ao lado do `HttpRecipeAiClient`, selecionado por `BuildConfig.USE_CLOUD_FUNCTIONS`.

**Tech Stack:** Node 20, firebase-functions v2, Firebase App Check (Play Integrity), Kotlin, Hilt, Gradle version catalog.

## Global Constraints

- Branch de trabalho: `cloud-functions-gemini`.
- Projeto Firebase: `receitanamedida`. Regiao: `southamerica-east1`.
- Package Android: `br.com.receitanamedida`.
- Node `>=20`, ESM (`type: module`) em todo codigo do backend e das functions.
- Prompt, `PROMPT_VERSION` (`recipe-ai-layered-v1`), `SCHEMA_VERSION` (`recipe-ai-v1`) e o texto do `systemPrompt` NAO podem ser alterados por este plano.
- Nenhum teste faz chamada real ao Gemini.
- Comentarios em codigo, quando existirem, em portugues.
- Docs do projeto sao escritos sem acentuacao; siga o padrao.
- `GEMINI_API_KEY` nunca aparece em codigo, log ou git.
- Envelope do callable nas duas direcoes: `{ "payload": "<json string>" }`.
- `HttpRecipeAiClient`, `backend/` e `RECIPE_AI_BASE_URL` permanecem ate a Task 8.

---

### Task 1: Mover o nucleo de IA para `functions/src/`

Move `gemini.mjs`, `schema.mjs` e os testes para `functions/`, e faz o servidor local importar de la. Nenhuma linha de logica muda - so o endereco dos arquivos.

**Files:**
- Create: `functions/src/gemini.mjs` (git mv de `backend/src/gemini.mjs`)
- Create: `functions/src/schema.mjs` (git mv de `backend/src/schema.mjs`)
- Create: `functions/test/gemini.test.mjs` (git mv de `backend/test/gemini.test.mjs`)
- Create: `functions/package.json`
- Modify: `backend/src/server.mjs:2-3`
- Modify: `backend/package.json`

**Interfaces:**
- Consumes: nada.
- Produces: `functions/src/gemini.mjs` exporta `adaptRecipeWithGemini(request)`, `prepareRecipeInput(value)`, `PROMPT_VERSION`. `functions/src/schema.mjs` exporta `validateRecipeContract(recipe)`, `geminiRecipeSchema`, `SCHEMA_VERSION`.

- [ ] **Step 1: Confirmar que os testes passam antes de mexer**

Run: `npm test --prefix backend`
Expected: 3 testes passando (`prepareRecipeInput preserves...`, `prepareRecipeInput normalizes...`, `prompt version is explicit`).

Se falhar aqui, pare: o problema e anterior a este plano.

- [ ] **Step 2: Mover os arquivos preservando historico**

```bash
mkdir -p functions/src functions/test
git mv backend/src/gemini.mjs functions/src/gemini.mjs
git mv backend/src/schema.mjs functions/src/schema.mjs
git mv backend/test/gemini.test.mjs functions/test/gemini.test.mjs
```

- [ ] **Step 3: Corrigir o import relativo no teste movido**

Em `functions/test/gemini.test.mjs`, a linha 4 continua valida (`../src/gemini.mjs`) porque o teste e o src se moveram juntos. Confirme:

Run: `grep -n "from \"../src/gemini.mjs\"" functions/test/gemini.test.mjs`
Expected: linha 4 encontrada. Nenhuma edicao necessaria.

- [ ] **Step 4: Criar `functions/package.json`**

```json
{
  "name": "receita-na-medida-functions",
  "private": true,
  "type": "module",
  "main": "index.mjs",
  "scripts": {
    "check": "node --check index.mjs && node --check src/gemini.mjs && node --check src/schema.mjs",
    "test": "node --test",
    "serve": "firebase emulators:start --only functions"
  },
  "engines": {
    "node": "20"
  },
  "dependencies": {
    "firebase-functions": "^6.0.0"
  },
  "devDependencies": {
    "firebase-admin": "^13.0.0"
  }
}
```

O campo `engines.node` e `"20"` exato, nao um range: o deploy do Firebase usa esse valor para escolher o runtime e rejeita ranges.

- [ ] **Step 5: Rodar os testes movidos**

```bash
npm test --prefix functions
```

Expected: os mesmos 3 testes passando. `node --test` nao precisa de `npm install` para estes, pois nao importam `firebase-functions`.

- [ ] **Step 6: Apontar o servidor local para o novo local**

Em `backend/src/server.mjs`, trocar as linhas 2-3:

```javascript
import { adaptRecipeWithGemini } from "../../functions/src/gemini.mjs";
import { validateRecipeContract } from "../../functions/src/schema.mjs";
```

- [ ] **Step 7: Ajustar o script `check` do backend**

Em `backend/package.json`, o script `check` referencia arquivos que sairam. Substituir por:

```json
    "check": "node --check src/server.mjs",
```

E remover o script `test` do `backend/package.json` (os testes agora vivem em `functions/`).

- [ ] **Step 8: Verificar que o servidor local ainda sobe**

```bash
node --check backend/src/server.mjs && PORT=8788 node backend/src/server.mjs & sleep 2; curl -s localhost:8788/health; kill %1
```

Expected: `{"ok":true}`

- [ ] **Step 9: Commit**

```bash
git add functions/ backend/
git commit -m "Move AI core to functions/src as single source of truth

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 2: Handler puro da Function

Separa a borda (App Check, Firebase) da logica de borda testavel (validacao de entrada, envelope, mapeamento de erro). Este handler nao importa nada do Firebase alem de `HttpsError`, entao roda em `node --test`.

**Files:**
- Create: `functions/src/handler.mjs`
- Test: `functions/test/handler.test.mjs`

**Interfaces:**
- Consumes: `adaptRecipeWithGemini(request)` e `validateRecipeContract(recipe)` da Task 1.
- Produces: `handleAdaptRecipe(data, deps)` onde `data` e `{ payload: string }`, `deps` e `{ adapt, validate }` e o retorno e `{ payload: string }`. Lanca `HttpsError`. Usado pela Task 3.

- [ ] **Step 1: Escrever os testes que falham**

Criar `functions/test/handler.test.mjs`:

```javascript
import test from "node:test";
import assert from "node:assert/strict";

import { handleAdaptRecipe } from "../src/handler.mjs";

const recipe = { schema_version: "recipe-ai-v1", groups: [] };
const okDeps = {
  adapt: async () => recipe,
  validate: () => []
};

test("envelopa a receita adaptada como json string", async () => {
  const result = await handleAdaptRecipe(
    { payload: JSON.stringify({ input_text: "2 xicaras de farinha" }) },
    okDeps
  );

  assert.deepEqual(JSON.parse(result.payload), recipe);
});

test("repassa o request desserializado para o adaptador", async () => {
  let received = null;
  await handleAdaptRecipe(
    { payload: JSON.stringify({ input_text: "1 ovo", input_type: "single_item" }) },
    { ...okDeps, adapt: async request => { received = request; return recipe; } }
  );

  assert.equal(received.input_text, "1 ovo");
  assert.equal(received.input_type, "single_item");
});

test("rejeita payload ausente com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({}, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("rejeita payload que nao e json com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: "nao e json" }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("rejeita input_text ausente com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: JSON.stringify({ input_type: "recipe" }) }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("rejeita input_text que nao e string com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: JSON.stringify({ input_text: 42 }) }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("resposta fora do contrato vira internal", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { adapt: async () => ({}), validate: () => ["schema_version ausente"] }
    ),
    error => error.code === "internal"
  );
});

test("falha do gemini vira unavailable", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { ...okDeps, adapt: async () => { throw new Error("Todos os modelos Gemini falharam."); } }
    ),
    error => error.code === "unavailable"
  );
});

test("chave ausente vira internal", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { ...okDeps, adapt: async () => { throw new Error("GEMINI_API_KEY nao configurada no backend."); } }
    ),
    error => error.code === "internal"
  );
});

test("mensagem de erro nao vaza detalhe interno do gemini", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { ...okDeps, adapt: async () => { throw new Error("gemini-3.6-flash: quota exceeded for project 263765383276"); } }
    ),
    error => !/263765383276|quota exceeded/.test(error.message)
  );
});
```

- [ ] **Step 2: Rodar os testes para ver falhar**

Run: `npm test --prefix functions`
Expected: FAIL com `Cannot find module` apontando para `../src/handler.mjs`.

- [ ] **Step 3: Instalar as dependencias das functions**

```bash
npm install --prefix functions
```

Necessario agora porque `handler.mjs` importa `HttpsError` de `firebase-functions`.

- [ ] **Step 4: Implementar o handler**

Criar `functions/src/handler.mjs`:

```javascript
import { HttpsError } from "firebase-functions/v2/https";

export async function handleAdaptRecipe(data, deps) {
  const request = parsePayload(data);

  if (!request.input_text || typeof request.input_text !== "string") {
    throw new HttpsError("invalid-argument", "input_text e obrigatorio.");
  }

  let recipe;
  try {
    recipe = await deps.adapt(request);
  } catch (error) {
    // O detalhe do Gemini pode conter id de projeto e nome de modelo; fica so no log.
    console.error("Falha ao adaptar receita:", error);
    throw new HttpsError(codeForAdaptError(error), "Nao foi possivel adaptar a receita agora.");
  }

  const errors = deps.validate(recipe);
  if (errors.length > 0) {
    console.error("Resposta fora do contrato:", errors);
    throw new HttpsError("internal", "Resposta da IA fora do contrato.");
  }

  return { payload: JSON.stringify(recipe) };
}

function parsePayload(data) {
  if (!data || typeof data.payload !== "string") {
    throw new HttpsError("invalid-argument", "payload e obrigatorio.");
  }
  try {
    return JSON.parse(data.payload);
  } catch {
    throw new HttpsError("invalid-argument", "payload nao e um JSON valido.");
  }
}

function codeForAdaptError(error) {
  const message = error?.message ?? "";
  if (/GEMINI_API_KEY/.test(message)) return "internal";
  return "unavailable";
}
```

- [ ] **Step 5: Rodar os testes para ver passar**

Run: `npm test --prefix functions`
Expected: 13 testes passando (3 de `gemini.test.mjs` + 10 de `handler.test.mjs`).

- [ ] **Step 6: Ignorar node_modules**

Acrescentar ao final de `.gitignore`:

```text
# Node
node_modules/
functions/.env.local
```

- [ ] **Step 7: Commit**

```bash
git add functions/src/handler.mjs functions/test/handler.test.mjs functions/package.json functions/package-lock.json .gitignore
git commit -m "Add testable adapt-recipe handler for the callable function

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 3: Function `adaptRecipe` e config do Firebase

Liga o handler ao Firebase: regiao, App Check, secret e limites de custo. Esta task termina com o emulador servindo a Function.

**Files:**
- Create: `functions/index.mjs`
- Create: `firebase.json`
- Create: `.firebaserc`
- Create: `functions/.env.local` (fora do git)
- Create: `functions/README.md`
- Delete: `backend/README.md` (conteudo migra para `functions/README.md`)

**Interfaces:**
- Consumes: `handleAdaptRecipe(data, deps)` da Task 2.
- Produces: callable `adaptRecipe` em `southamerica-east1`, consumida pela Task 6.

- [ ] **Step 1: Escrever `functions/index.mjs`**

```javascript
import { onCall } from "firebase-functions/v2/https";
import { defineSecret, defineString } from "firebase-functions/params";

import { adaptRecipeWithGemini } from "./src/gemini.mjs";
import { validateRecipeContract } from "./src/schema.mjs";
import { handleAdaptRecipe } from "./src/handler.mjs";

const geminiApiKey = defineSecret("GEMINI_API_KEY");
const geminiModels = defineString("GEMINI_MODELS", { default: "gemini-3.6-flash" });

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
    // gemini.mjs le a chave e os modelos de process.env; o secret so existe em runtime.
    process.env.GEMINI_API_KEY = geminiApiKey.value();
    process.env.GEMINI_MODELS = geminiModels.value();

    return handleAdaptRecipe(request.data, {
      adapt: adaptRecipeWithGemini,
      validate: validateRecipeContract
    });
  }
);
```

- [ ] **Step 2: Verificar a sintaxe**

Run: `npm run check --prefix functions`
Expected: sem saida e exit 0.

- [ ] **Step 3: Criar `.firebaserc`**

```json
{
  "projects": {
    "default": "receitanamedida"
  }
}
```

- [ ] **Step 4: Criar `firebase.json`**

```json
{
  "functions": [
    {
      "source": "functions",
      "codebase": "default",
      "runtime": "nodejs20",
      "ignore": [
        "node_modules",
        ".git",
        "test",
        ".env.local",
        "firebase-debug.log"
      ]
    }
  ],
  "emulators": {
    "functions": {
      "port": 5001
    },
    "ui": {
      "enabled": true
    },
    "singleProjectMode": true
  }
}
```

- [ ] **Step 5: Criar `functions/.env.local` com a chave de desenvolvimento**

```bash
printf 'GEMINI_API_KEY=%s\nGEMINI_MODELS=gemini-3.6-flash,gemini-3.5-flash-lite,gemini-3.5-flash\n' "$GEMINI_API_KEY" > functions/.env.local
```

Requer `GEMINI_API_KEY` exportada no shell. O arquivo ja esta no `.gitignore` pela Task 2.

- [ ] **Step 6: Confirmar que o emulador sobe**

```bash
firebase emulators:start --only functions
```

Expected: log com `functions[southamerica-east1-adaptRecipe]: http function initialized`. Encerre com Ctrl+C.

Se o comando `firebase` nao existir: `npm install -g firebase-tools` e `firebase login`.

- [ ] **Step 7: Escrever `functions/README.md`**

````markdown
# Receita na Medida Functions

Cloud Function que adapta receitas com o Gemini, mantendo a chave fora do APK.

## Rodar no emulador

```bash
npm install --prefix functions
firebase emulators:start --only functions
```

A chave local vem de `functions/.env.local`, fora do git:

```text
GEMINI_API_KEY=sua-chave
GEMINI_MODELS=gemini-3.6-flash,gemini-3.5-flash-lite,gemini-3.5-flash
```

O build debug do Android aponta o SDK ao emulador automaticamente.

## Function

Callable `adaptRecipe`, regiao `southamerica-east1`, App Check obrigatorio.

Entrada e saida usam o mesmo envelope:

```json
{ "payload": "<json string>" }
```

O JSON de entrada e o request `recipe-ai-v1` descrito em
`docs/16-ai-request-architecture.md`. A saida e a receita estruturada.

## Testes

```bash
npm test --prefix functions
```

Nenhum teste chama o Gemini de verdade.
````

- [ ] **Step 8: Remover o README do backend**

```bash
git rm backend/README.md
```

O conteudo relevante ja esta em `functions/README.md`. O `backend/` continua funcional ate a Task 8.

- [ ] **Step 9: Commit**

```bash
git add functions/index.mjs functions/README.md firebase.json .firebaserc
git commit -m "Add adaptRecipe callable function with App Check and secret

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 4: Publicar o secret e fazer o primeiro deploy

Sem isto, o app nao tem o que chamar. Esta task nao produz codigo, mas produz a Function no ar - o deliverable que a Task 6 verifica.

**Files:** nenhum.

**Interfaces:**
- Consumes: a Function da Task 3.
- Produces: `adaptRecipe` publicada em `southamerica-east1`.

- [ ] **Step 1: Gravar a chave no Secret Manager**

```bash
firebase functions:secrets:set GEMINI_API_KEY
```

Cole a chave quando pedido. O valor nao aparece no shell nem no git.

- [ ] **Step 2: Definir os modelos como parametro nao secreto**

```bash
printf 'GEMINI_MODELS=gemini-3.6-flash,gemini-3.5-flash-lite,gemini-3.5-flash\n' > functions/.env
git add functions/.env
```

`.env` (sem `.local`) vai para o git: nao contem segredo e garante o mesmo fallback de modelos em qualquer deploy.

- [ ] **Step 3: Deploy**

```bash
firebase deploy --only functions
```

Expected: `Deploy complete!` e a Function listada como `adaptRecipe(southamerica-east1)`.

Na primeira vez o Firebase pede para habilitar APIs (`cloudfunctions`, `cloudbuild`, `artifactregistry`, `secretmanager`). Aceite.

- [ ] **Step 4: Confirmar que App Check esta barrando**

```bash
curl -s -X POST \
  "https://southamerica-east1-receitanamedida.cloudfunctions.net/adaptRecipe" \
  -H "Content-Type: application/json" \
  -d '{"data":{"payload":"{\"input_text\":\"2 ovos\"}"}}'
```

Expected: erro `unauthenticated` ou `Unauthorized`. **Uma resposta 200 aqui e falha da task** - significa que o App Check nao esta sendo exigido e a Function e um proxy Gemini aberto.

- [ ] **Step 5: Commit**

```bash
git commit -m "Pin Gemini model fallback list for deploys

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 5: Firebase e App Check no Android

Adiciona o plugin, as dependencias e inicializa o App Check. Nenhum codigo de IA muda ainda - ao fim desta task o app compila e roda exatamente como antes, agora com Firebase inicializado.

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `build.gradle.kts`
- Modify: `app/build.gradle.kts:1-7` (plugins), `:14-21` (defaultConfig), dependencies
- Modify: `app/src/main/java/br/com/receitanamedida/ReceitaNaMedidaApplication.kt`
- Create: `app/google-services.json.example`
- Modify: `README.md`

**Interfaces:**
- Consumes: a Function publicada na Task 4.
- Produces: `BuildConfig.USE_CLOUD_FUNCTIONS` (Boolean) e `BuildConfig.USE_FUNCTIONS_EMULATOR` (Boolean), consumidos pela Task 6.

- [ ] **Step 1: Confirmar o build atual verde**

Run: `./gradlew :app:assembleDebug :app:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`.

Se falhar aqui, pare: o problema e anterior a este plano.

- [ ] **Step 2: Declarar as versoes no catalogo**

Em `gradle/libs.versions.toml`, acrescentar em `[versions]`:

```toml
googleServices = "4.4.3"
firebaseBom = "34.1.0"
```

Em `[libraries]`:

```toml
firebase-bom = { module = "com.google.firebase:firebase-bom", version.ref = "firebaseBom" }
firebase-functions = { module = "com.google.firebase:firebase-functions-ktx" }
firebase-appcheck-playintegrity = { module = "com.google.firebase:firebase-appcheck-playintegrity" }
firebase-appcheck-debug = { module = "com.google.firebase:firebase-appcheck-debug" }
```

Em `[plugins]`:

```toml
google-services = { id = "com.google.gms.google-services", version.ref = "googleServices" }
```

- [ ] **Step 3: Registrar o plugin na raiz**

Em `build.gradle.kts`, acrescentar dentro de `plugins`:

```kotlin
    alias(libs.plugins.google.services) apply false
```

- [ ] **Step 4: Aplicar o plugin no app**

Em `app/build.gradle.kts`, acrescentar ao bloco `plugins`:

```kotlin
    alias(libs.plugins.google.services)
```

- [ ] **Step 5: Adicionar as flags de build**

Em `app/build.gradle.kts`, dentro de `buildTypes`, substituir o bloco inteiro por:

```kotlin
    buildTypes {
        debug {
            buildConfigField("boolean", "USE_CLOUD_FUNCTIONS", "true")
            buildConfigField("boolean", "USE_FUNCTIONS_EMULATOR", "true")
        }
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            buildConfigField("boolean", "USE_CLOUD_FUNCTIONS", "true")
            buildConfigField("boolean", "USE_FUNCTIONS_EMULATOR", "false")
        }
    }
```

`RECIPE_AI_BASE_URL` continua em `defaultConfig` sem mudanca: o `HttpRecipeAiClient` ainda existe.

- [ ] **Step 6: Adicionar as dependencias**

Em `app/build.gradle.kts`, dentro de `dependencies`, logo depois do bloco do Compose BOM:

```kotlin
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.functions)
    implementation(libs.firebase.appcheck.playintegrity)
    debugImplementation(libs.firebase.appcheck.debug)
```

- [ ] **Step 7: Inicializar o App Check**

Substituir `app/src/main/java/br/com/receitanamedida/ReceitaNaMedidaApplication.kt` por:

```kotlin
package br.com.receitanamedida

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ReceitaNaMedidaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
            if (BuildConfig.DEBUG) {
                DebugAppCheckProviderFactory.getInstance()
            } else {
                PlayIntegrityAppCheckProviderFactory.getInstance()
            },
        )
    }
}
```

- [ ] **Step 8: Compilar e rodar os testes**

Run: `./gradlew :app:assembleDebug :app:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`.

Se falhar com `File google-services.json is missing`, confirme que `app/google-services.json` existe. Ele esta no `.gitignore`.

- [ ] **Step 9: Registrar o token de debug do App Check**

Instale o debug build e leia o logcat:

```bash
./gradlew :app:installDebug
adb logcat -s DebugAppCheckProvider
```

Copie o UUID impresso e cadastre em Firebase Console > App Check > app Android > Gerenciar tokens de depuracao.

- [ ] **Step 10: Documentar o google-services.json ausente**

Criar `app/google-services.json.example` com a estrutura, sem valores reais:

```json
{
  "project_info": {
    "project_number": "SEU_PROJECT_NUMBER",
    "project_id": "receitanamedida",
    "storage_bucket": "receitanamedida.firebasestorage.app"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "SEU_APP_ID",
        "android_client_info": {
          "package_name": "br.com.receitanamedida"
        }
      },
      "oauth_client": [],
      "api_key": [
        {
          "current_key": "SUA_API_KEY"
        }
      ],
      "services": {
        "appinvite_service": {
          "other_platform_oauth_client": []
        }
      }
    }
  ],
  "configuration_version": "1"
}
```

Acrescentar ao `README.md` do projeto, na secao de setup:

```markdown
## Firebase

O arquivo `app/google-services.json` nao vai para o git. Baixe o seu em
Firebase Console > Configuracoes do projeto > app Android `br.com.receitanamedida`,
ou copie `app/google-services.json.example` e preencha os valores.

Sem esse arquivo o build falha com `File google-services.json is missing`.
```

- [ ] **Step 11: Commit**

```bash
git add gradle/libs.versions.toml build.gradle.kts app/build.gradle.kts \
  app/src/main/java/br/com/receitanamedida/ReceitaNaMedidaApplication.kt \
  app/google-services.json.example README.md
git commit -m "Add Firebase SDK and App Check to the Android app

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 6: `FunctionsRecipeAiClient`

Cliente que fala com a Function. Depende de uma abstracao fina (`CallableInvoker`) para ser testavel sem `FirebaseFunctions`, que e final e nao se deixa fakear.

**Files:**
- Create: `app/src/main/java/br/com/receitanamedida/core/ai/client/CallableInvoker.kt`
- Create: `app/src/main/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClient.kt`
- Create: `app/src/main/java/br/com/receitanamedida/core/ai/client/FirebaseCallableInvoker.kt`
- Test: `app/src/test/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClientTest.kt`
- Modify: `app/src/main/java/br/com/receitanamedida/core/di/AiModule.kt`

**Interfaces:**
- Consumes: `RecipeAiClient`, `RecipeAiRequest`, `RecipeAiResult`, `RecipeAiJsonParser.requestJson`/`parse`, `StructuredRecipeValidator.validate`, `BuildConfig.USE_CLOUD_FUNCTIONS` e `BuildConfig.USE_FUNCTIONS_EMULATOR` da Task 5.
- Produces: `FunctionsRecipeAiClient(invoker, validator)` e `fun interface CallableInvoker { suspend fun call(payload: String): String }`.

- [ ] **Step 1: Escrever o teste que falha**

Criar `app/src/test/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClientTest.kt`:

```kotlin
package br.com.receitanamedida.core.ai.client

import br.com.receitanamedida.core.ai.model.RecipeAdaptationTarget
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import br.com.receitanamedida.core.ai.model.RecipeInputType
import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FunctionsRecipeAiClientTest {
    private val request = RecipeAiRequest(
        inputText = "2 xicaras de farinha",
        inputType = RecipeInputType.SingleItem,
        target = RecipeAdaptationTarget(
            profile = "br_metric",
            dryIngredients = "grams",
            liquids = "milliliters",
            temperature = "celsius",
            panSize = "centimeters",
            outputLanguageTag = "pt-BR",
            specificUnit = "g",
        ),
        languageTag = "pt-BR",
        itemNameText = null,
        quantityText = null,
    )

    @Test
    fun `envia o request serializado para a function`() = runTest {
        var sent: String? = null
        val client = FunctionsRecipeAiClient(
            invoker = { payload -> sent = payload; validRecipeJson() },
            validator = StructuredRecipeValidator(),
        )

        client.adaptRecipe(request)

        val body = JSONObject(requireNotNull(sent))
        assertThat(body.getString("input_text")).isEqualTo("2 xicaras de farinha")
        assertThat(body.getString("input_type")).isEqualTo("single_item")
        assertThat(body.getJSONObject("target").getString("specific_unit")).isEqualTo("g")
    }

    @Test
    fun `devolve sucesso quando a receita respeita o contrato`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { validRecipeJson() },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat(result).isInstanceOf(RecipeAiResult.Success::class.java)
        assertThat((result as RecipeAiResult.Success).recipe.schemaVersion).isEqualTo("recipe-ai-v1")
    }

    @Test
    fun `devolve falha quando o invoker lanca`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { throw IllegalStateException("unavailable") },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat(result).isInstanceOf(RecipeAiResult.Failure::class.java)
    }

    @Test
    fun `devolve falha quando a resposta nao e json`() = runTest {
        val client = FunctionsRecipeAiClient(
            invoker = { "nao e json" },
            validator = StructuredRecipeValidator(),
        )

        val result = client.adaptRecipe(request)

        assertThat(result).isInstanceOf(RecipeAiResult.Failure::class.java)
    }

    private fun validRecipeJson(): String = """
        {
          "schema_version": "recipe-ai-v1",
          "title": "Farinha de trigo",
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
          "preparation": null,
          "metadata": null
        }
    """.trimIndent()
}
```

Se o construtor de `RecipeAiRequest` ou `RecipeAdaptationTarget` divergir, leia
`app/src/main/java/br/com/receitanamedida/core/ai/model/RecipeAiModels.kt` e ajuste os
nomes dos parametros - o restante do teste continua valido.

- [ ] **Step 2: Rodar o teste para ver falhar**

Run: `./gradlew :app:testDebugUnitTest --tests "*FunctionsRecipeAiClientTest*"`
Expected: FAIL na compilacao, `Unresolved reference: FunctionsRecipeAiClient`.

- [ ] **Step 3: Criar a abstracao de transporte**

`app/src/main/java/br/com/receitanamedida/core/ai/client/CallableInvoker.kt`:

```kotlin
package br.com.receitanamedida.core.ai.client

fun interface CallableInvoker {
    suspend fun call(payload: String): String
}
```

- [ ] **Step 4: Implementar o cliente**

`app/src/main/java/br/com/receitanamedida/core/ai/client/FunctionsRecipeAiClient.kt`:

```kotlin
package br.com.receitanamedida.core.ai.client

import br.com.receitanamedida.core.ai.model.RecipeAiJsonParser
import br.com.receitanamedida.core.ai.model.RecipeAiRequest
import br.com.receitanamedida.core.ai.model.RecipeAiResult
import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator

class FunctionsRecipeAiClient(
    private val invoker: CallableInvoker,
    private val validator: StructuredRecipeValidator,
) : RecipeAiClient {
    override suspend fun adaptRecipe(request: RecipeAiRequest): RecipeAiResult =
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
            RecipeAiResult.Failure("Nao foi possivel adaptar a receita.", error)
        }
}
```

- [ ] **Step 5: Rodar o teste para ver passar**

Run: `./gradlew :app:testDebugUnitTest --tests "*FunctionsRecipeAiClientTest*"`
Expected: 4 testes passando.

- [ ] **Step 6: Implementar o invoker real**

`app/src/main/java/br/com/receitanamedida/core/ai/client/FirebaseCallableInvoker.kt`:

```kotlin
package br.com.receitanamedida.core.ai.client

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

class FirebaseCallableInvoker(
    private val functions: FirebaseFunctions,
) : CallableInvoker {
    override suspend fun call(payload: String): String {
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

- [ ] **Step 7: Ligar tudo no AiModule**

Substituir `app/src/main/java/br/com/receitanamedida/core/di/AiModule.kt` por:

```kotlin
package br.com.receitanamedida.core.di

import br.com.receitanamedida.BuildConfig
import br.com.receitanamedida.core.ai.client.FirebaseCallableInvoker
import br.com.receitanamedida.core.ai.client.FunctionsRecipeAiClient
import br.com.receitanamedida.core.ai.client.HttpRecipeAiClient
import br.com.receitanamedida.core.ai.client.RecipeAiClient
import br.com.receitanamedida.core.ai.validation.StructuredRecipeValidator
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.functions.ktx.functions
import com.google.firebase.ktx.Firebase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {
    @Provides
    @Singleton
    fun provideStructuredRecipeValidator(): StructuredRecipeValidator =
        StructuredRecipeValidator()

    @Provides
    @Singleton
    fun provideFirebaseFunctions(): FirebaseFunctions =
        Firebase.functions("southamerica-east1").apply {
            if (BuildConfig.USE_FUNCTIONS_EMULATOR) {
                // 10.0.2.2 e o localhost da maquina visto de dentro do emulador Android.
                useEmulator("10.0.2.2", 5001)
            }
        }

    @Provides
    @Singleton
    fun provideRecipeAiClient(
        validator: StructuredRecipeValidator,
        functions: FirebaseFunctions,
    ): RecipeAiClient =
        if (BuildConfig.USE_CLOUD_FUNCTIONS) {
            FunctionsRecipeAiClient(
                invoker = FirebaseCallableInvoker(functions),
                validator = validator,
            )
        } else {
            HttpRecipeAiClient(
                baseUrl = BuildConfig.RECIPE_AI_BASE_URL,
                validator = validator,
            )
        }
}
```

- [ ] **Step 8: Rodar a suite inteira**

Run: `./gradlew :app:assembleDebug :app:testDebugUnitTest`
Expected: `BUILD SUCCESSFUL`, sem regressao nos testes existentes.

- [ ] **Step 9: Commit**

```bash
git add app/src/main/java/br/com/receitanamedida/core/ai/client/ \
  app/src/main/java/br/com/receitanamedida/core/di/AiModule.kt \
  app/src/test/java/br/com/receitanamedida/core/ai/client/
git commit -m "Route recipe adaptation through the callable function

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```

---

### Task 7: Validacao ponta a ponta

Nenhum codigo. Esta task existe porque o criterio de conclusao da spec e comportamental: so depois dela a Task 8 pode rodar.

**Files:** nenhum.

- [ ] **Step 1: Validar contra o emulador**

Suba o emulador e instale o debug build:

```bash
firebase emulators:start --only functions
```

Em outro terminal: `./gradlew :app:installDebug`

Adapte uma receita no app. Expected: resultado correto na tela, e no log do emulador uma invocacao de `adaptRecipe`.

- [ ] **Step 2: Confirmar que o App Check de debug funcionou**

No log do emulador, Expected: nenhuma rejeicao de App Check. Se aparecer, revise o token de debug cadastrado na Task 5 Step 9.

- [ ] **Step 3: Validar contra producao com build release assinado**

Gere um release assinado com a chave cadastrada no Play Console e instale:

```bash
./gradlew :app:assembleRelease
```

Adapte uma receita. Expected: sucesso.

Se falhar com App Check: confirme que o SHA-256 da chave de assinatura esta cadastrado em Firebase Console > Configuracoes do projeto > app Android, e que Play Integrity esta habilitado em App Check.

- [ ] **Step 4: Confirmar que a chave nao esta no APK**

```bash
unzip -p app/build/outputs/apk/release/app-release.apk classes.dex | strings | grep -i "AIzaSy" | sort -u
```

Expected: no maximo a API key do Firebase (`AIzaSyDEOWzJcztx1K8euS96Y1eAVggUqRkVqac`), que e publica por design e restringida por package name. **A `GEMINI_API_KEY` nao pode aparecer.**

- [ ] **Step 5: Verificar os logs da Function em producao**

```bash
firebase functions:log --only adaptRecipe
```

Expected: invocacoes com sucesso, nenhuma mensagem de erro de contrato.

---

### Task 8: Remover o caminho antigo

So execute depois da Task 7 passar inteira. Ate aqui, um `git revert` do Android devolve o app ao servidor local.

**Files:**
- Delete: `backend/` (diretorio inteiro)
- Delete: `app/src/main/java/br/com/receitanamedida/core/ai/client/HttpRecipeAiClient.kt`
- Modify: `app/build.gradle.kts`
- Modify: `app/src/main/java/br/com/receitanamedida/core/di/AiModule.kt`
- Modify: `docs/16-ai-request-architecture.md`

- [ ] **Step 1: Remover o servidor local**

```bash
git rm -r backend/
```

- [ ] **Step 2: Remover o cliente HTTP**

```bash
git rm app/src/main/java/br/com/receitanamedida/core/ai/client/HttpRecipeAiClient.kt
```

- [ ] **Step 3: Remover as flags obsoletas**

Em `app/build.gradle.kts`, apagar de `defaultConfig` a linha:

```kotlin
        buildConfigField("String", "RECIPE_AI_BASE_URL", "\"http://10.0.2.2:8787\"")
```

E apagar `USE_CLOUD_FUNCTIONS` de ambos os `buildTypes`. `USE_FUNCTIONS_EMULATOR` permanece: ainda distingue emulador de producao.

- [ ] **Step 4: Simplificar o AiModule**

Substituir `provideRecipeAiClient` por:

```kotlin
    @Provides
    @Singleton
    fun provideRecipeAiClient(
        validator: StructuredRecipeValidator,
        functions: FirebaseFunctions,
    ): RecipeAiClient = FunctionsRecipeAiClient(
        invoker = FirebaseCallableInvoker(functions),
        validator = validator,
    )
```

E remover os imports de `HttpRecipeAiClient` e `BuildConfig` se nenhum outro uso restar no arquivo.

- [ ] **Step 5: Atualizar a doc de arquitetura**

Em `docs/16-ai-request-architecture.md`, as mencoes a `backend/src/gemini.mjs` e
`backend/src/schema.mjs` passam a `functions/src/gemini.mjs` e `functions/src/schema.mjs`.
A palavra "backend" no texto corrido passa a "function" onde se refere ao servidor.

Run: `grep -n "backend/src" docs/16-ai-request-architecture.md`
Expected: nenhuma ocorrencia depois da edicao.

- [ ] **Step 6: Rodar tudo**

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest && npm test --prefix functions
```

Expected: `BUILD SUCCESSFUL` e os testes de `functions/` passando.

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "Remove local AI server and HTTP client

Co-Authored-By: Claude Opus 5 <noreply@anthropic.com>"
```
