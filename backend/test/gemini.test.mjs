import test from "node:test";
import assert from "node:assert/strict";

import { prepareRecipeInput, PROMPT_VERSION } from "../src/gemini.mjs";

test("prepareRecipeInput preserves culinary text inside markdown links", () => {
  const input = "2 ovos e [100 g de queijo](https://example.test/queijo) [[1](https://source.test)]";

  assert.equal(
    prepareRecipeInput(input),
    "2 ovos e [100 g de queijo](https://example.test/queijo) [[1](https://source.test)]"
  );
});

test("prepareRecipeInput normalizes line endings without semantic cleanup", () => {
  const input = "Ingredientes\r\n- 1 xicara de farinha   \rFonte: https://example.test";

  assert.equal(
    prepareRecipeInput(input),
    "Ingredientes\n- 1 xicara de farinha\nFonte: https://example.test"
  );
});

test("prompt version is explicit", () => {
  assert.equal(PROMPT_VERSION, "recipe-ai-layered-v1");
});
