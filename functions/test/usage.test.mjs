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
