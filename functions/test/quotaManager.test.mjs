import test from "node:test";
import assert from "node:assert/strict";

import {
  DEFAULT_QUOTA_POLICY,
  createQuotaManager
} from "../src/quotaManager.mjs";

const { freeDailyBase, premiumMonthlyLimit } = DEFAULT_QUOTA_POLICY;

function fakeStore(initial = {}) {
  const docs = { ...initial };
  return {
    docs,
    usageRef: uid => `usage/${uid}`,
    entitlementRef: uid => `entitlement/${uid}`,
    runTransaction: async fn => fn({
      get: async id => ({ exists: id in docs, data: () => docs[id] }),
      set: (id, value) => { docs[id] = value; }
    })
  };
}

const now = () => new Date("2026-09-20T12:00:00Z");

test("Free recebe cinco adaptacoes base por dia", async () => {
  const store = fakeStore();
  const quota = createQuotaManager({ ...store, now });

  for (let index = 0; index < freeDailyBase; index += 1) {
    await quota.reserveAdaptation("uid-1");
  }

  const usage = await quota.getUsage("uid-1");
  assert.equal(usage.adaptations.remaining, 0);
  assert.equal(usage.adaptations.rewardedAvailable, true);
});

test("Rewarded libera exatamente uma nova adaptacao e nao duplica o evento", async () => {
  const store = fakeStore({
    "usage/uid-1": {
      dailyKey: "2026-09-20",
      freeBaseUsed: freeDailyBase,
      rewardedGranted: 0,
      rewardedConsumed: 0,
      rewardEventIds: [],
      monthlyKey: "2026-09",
      premiumMonthlyUsed: 0
    }
  });
  const quota = createQuotaManager({ ...store, now });

  await quota.grantRewardedCredit("uid-1", "reward-1");
  await quota.grantRewardedCredit("uid-1", "reward-1");
  const afterReward = await quota.getUsage("uid-1");
  assert.equal(afterReward.adaptations.remaining, 1);

  await quota.reserveAdaptation("uid-1");
  const afterUse = await quota.getUsage("uid-1");
  assert.equal(afterUse.adaptations.remaining, 0);
});

test("Premium usa uma cota mensal de trezentas adaptacoes", async () => {
  const store = fakeStore({
    "entitlement/uid-1": { plan: "PREMIUM", premiumExpiresAt: Date.parse("2026-10-01T00:00:00Z") }
  });
  const quota = createQuotaManager({ ...store, now });

  const result = await quota.reserveAdaptation("uid-1");
  assert.equal(result.usage.plan, "PREMIUM");
  assert.equal(result.usage.adaptations.remaining, premiumMonthlyLimit - 1);
  assert.equal(result.usage.savedRecipes.limit, null);
});

test("Falha apos reserva devolve a adaptacao ao mesmo periodo", async () => {
  const store = fakeStore();
  const quota = createQuotaManager({ ...store, now });

  const reservation = await quota.reserveAdaptation("uid-1");
  await quota.releaseAdaptation("uid-1", reservation.reservation);

  const usage = await quota.getUsage("uid-1");
  assert.equal(usage.adaptations.remaining, freeDailyBase);
});

test("politica recebida do Remote Config altera os limites sem mudar o app", async () => {
  const store = fakeStore();
  const quota = createQuotaManager({
    ...store,
    now,
    policy: {
      free_daily_base: 2,
      rewarded_bonus_limit: 3,
      premium_monthly_limit: 42,
      free_saved_recipes_limit: 7
    }
  });

  await quota.reserveAdaptation("uid-1");
  await quota.reserveAdaptation("uid-1");
  const usage = await quota.getUsage("uid-1");
  assert.equal(usage.adaptations.limit, 5);
  assert.equal(usage.policy.freeDailyBase, 2);
  assert.equal(usage.policy.premiumMonthlyLimit, 42);
  assert.equal(usage.savedRecipes.limit, 7);
});
