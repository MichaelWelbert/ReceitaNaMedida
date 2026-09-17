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
