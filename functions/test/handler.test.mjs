import test from "node:test";
import assert from "node:assert/strict";

import { handleAdaptRecipe } from "../src/handler.mjs";
import { RateLimitError } from "../src/rateLimiter.mjs";

const recipe = { schema_version: "recipe-ai-v1", groups: [] };
const noopLimiter = { reserve: async () => ({ remaining: 9 }), release: async () => {} };
const noopUsage = {
  plan: "FREE",
  adaptations: { remaining: 4, limit: 10, period: "DAILY" },
  savedRecipes: { limit: 20 }
};
const noopQuota = {
  reserveAdaptation: async () => ({ usage: noopUsage, reservation: "FREE_BASE" }),
  releaseAdaptation: async () => {},
  getUsage: async () => noopUsage,
  grantRewardedCredit: async () => noopUsage
};
const okDeps = {
  adapt: async () => recipe,
  validate: () => [],
  limiter: noopLimiter,
  quota: noopQuota,
  maxInputChars: 8000
};

test("envelopa a receita adaptada como json string", async () => {
  const result = await handleAdaptRecipe(
    { payload: JSON.stringify({ input_text: "2 xicaras de farinha" }) },
    { uid: "uid-1" },
    okDeps
  );

  assert.deepEqual(JSON.parse(result.payload), recipe);
});

test("repassa o request desserializado para o adaptador", async () => {
  let received = null;
  await handleAdaptRecipe(
    { payload: JSON.stringify({ input_text: "1 ovo", input_type: "single_item" }) },
    { uid: "uid-1" },
    { ...okDeps, adapt: async request => { received = request; return recipe; } }
  );

  assert.equal(received.input_text, "1 ovo");
  assert.equal(received.input_type, "single_item");
});

test("resolve o perfil do contrato v2 antes de adaptar", async () => {
  let received = null;
  await handleAdaptRecipe(
    {
      payload: JSON.stringify({
        contract_version: "recipe-adaptation-v2",
        input: { type: "recipe", text: "2 cups flour" },
        output: { language_tag: "pt-BR", measurement_profile_id: "AU_METRIC" }
      })
    },
    { uid: "uid-1" },
    { ...okDeps, adapt: async request => { received = request; return recipe; } }
  );

  assert.equal(received.input_text, "2 cups flour");
  assert.equal(received.target.profile_id, "AU_METRIC");
  assert.equal(received.language_tag, "pt-BR");
});

test("rejeita payload ausente com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({}, { uid: "uid-1" }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("rejeita payload que nao e json com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: "nao e json" }, { uid: "uid-1" }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("rejeita input_text ausente com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: JSON.stringify({ input_type: "recipe" }) }, { uid: "uid-1" }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("rejeita input_text que nao e string com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: JSON.stringify({ input_text: 42 }) }, { uid: "uid-1" }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("resposta fora do contrato vira internal", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { uid: "uid-1" },
      { ...okDeps, adapt: async () => ({}), validate: () => ["schema_version ausente"] }
    ),
    error => error.code === "internal"
  );
});

test("falha do gemini vira unavailable", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { uid: "uid-1" },
      { ...okDeps, adapt: async () => { throw new Error("Todos os modelos Gemini falharam."); } }
    ),
    error => error.code === "unavailable"
  );
});

test("chave ausente vira internal", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { uid: "uid-1" },
      { ...okDeps, adapt: async () => { throw new Error("GEMINI_API_KEY nao configurada no backend."); } }
    ),
    error => error.code === "internal"
  );
});

test("mensagem de erro nao vaza detalhe interno do gemini", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { uid: "uid-1" },
      { ...okDeps, adapt: async () => { throw new Error("gemini-3.6-flash: quota exceeded for project 263765383276"); } }
    ),
    error => !/263765383276|quota exceeded/.test(error.message)
  );
});

test("rejeita payload que desserializa para null com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: JSON.stringify(null) }, { uid: "uid-1" }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("rejeita payload que desserializa para nao-objeto com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: JSON.stringify(42) }, { uid: "uid-1" }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("rejeita payload que desserializa para array com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: JSON.stringify([1, 2, 3]) }, { uid: "uid-1" }, okDeps),
    error => error.code === "invalid-argument"
  );
});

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

test("resposta fora do contrato devolve credito", async () => {
  let released = null;
  const limiter = {
    reserve: async () => {},
    release: async uid => { released = uid; }
  };

  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { uid: "uid-1" },
      { ...okDeps, limiter, adapt: async () => ({}), validate: () => ["schema_version ausente"] }
    ),
    error => error.code === "internal"
  );

  assert.equal(released, "uid-1");
});

test("rejeita item_name_text acima do limite com invalid-argument e informa o limite", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      {
        payload: JSON.stringify({
          input_text: "1 ovo",
          item_name_text: "x".repeat(8001)
        })
      },
      { uid: "uid-1" },
      okDeps
    ),
    error => error.code === "invalid-argument" && error.details?.limit === 8000
  );
});

test("rejeita quantity_text acima do limite com invalid-argument e informa o limite", async () => {
  await assert.rejects(
    () => handleAdaptRecipe(
      {
        payload: JSON.stringify({
          input_text: "1 ovo",
          quantity_text: "x".repeat(8001)
        })
      },
      { uid: "uid-1" },
      okDeps
    ),
    error => error.code === "invalid-argument" && error.details?.limit === 8000
  );
});

test("reserva falhou e gemini falhou: release nao e chamado", async () => {
  let released = null;
  const limiter = {
    reserve: async () => { throw new Error("firestore indisponivel"); },
    release: async uid => { released = uid; }
  };

  await assert.rejects(
    () => handleAdaptRecipe(
      { payload: JSON.stringify({ input_text: "2 ovos" }) },
      { uid: "uid-1" },
      { ...okDeps, limiter, adapt: async () => { throw new Error("gemini fora"); } }
    )
  );

  assert.equal(released, null);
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

test("devolve o saldo junto da receita", async () => {
  const result = await handleAdaptRecipe(
    { payload: JSON.stringify({ input_text: "2 ovos" }) },
    { uid: "uid-1" },
    okDeps
  );

  assert.equal(result.remaining, 4);
  assert.deepEqual(result.usage, noopUsage);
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
