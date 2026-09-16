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

test("rejeita payload que desserializa para null com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: JSON.stringify(null) }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("rejeita payload que desserializa para nao-objeto com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: JSON.stringify(42) }, okDeps),
    error => error.code === "invalid-argument"
  );
});

test("rejeita payload que desserializa para array com invalid-argument", async () => {
  await assert.rejects(
    () => handleAdaptRecipe({ payload: JSON.stringify([1, 2, 3]) }, okDeps),
    error => error.code === "invalid-argument"
  );
});
