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
