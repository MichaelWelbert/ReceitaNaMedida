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

const limits = { perApp: 500 };
const now = () => new Date("2026-09-16T12:00:00Z");

test("reserve incrementa somente a cota global", async () => {
  const store = fakeStore();
  const limiter = createRateLimiter({ ...store, limits, now });

  await limiter.reserve();

  assert.equal(store.docs["_app"].count, 1);
});

test("reserve recusa com scope app ao atingir a cota global", async () => {
  const store = fakeStore({ "_app": { day: "2026-09-16", count: 500 } });
  const limiter = createRateLimiter({ ...store, limits, now });

  await assert.rejects(
    () => limiter.reserve(),
    error => error instanceof RateLimitError && error.scope === "app" && error.limit === 500
  );
});

test("release devolve o credito global", async () => {
  const store = fakeStore({
    "_app": { day: "2026-09-16", count: 40 }
  });
  const limiter = createRateLimiter({ ...store, limits, now });

  await limiter.release();

  assert.equal(store.docs["_app"].count, 39);
});

test("release nunca leva o contador abaixo de zero", async () => {
  const store = fakeStore({ "_app": { day: "2026-09-16", count: 0 } });
  const limiter = createRateLimiter({ ...store, limits, now });

  await limiter.release();

  assert.equal(store.docs["_app"].count, 0);
});

test("release de um dia antigo nao altera o contador do dia atual", async () => {
  const store = fakeStore({ "_app": { day: "2026-09-15", count: 7 } });
  const limiter = createRateLimiter({ ...store, limits, now });

  await limiter.release();

  assert.equal(store.docs["_app"].count, 7);
  assert.equal(store.docs["_app"].day, "2026-09-15");
});
