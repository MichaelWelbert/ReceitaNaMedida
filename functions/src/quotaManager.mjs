import { RateLimitError } from "./rateLimiter.mjs";

// Fallbacks de servidor para quando o Remote Config estiver indisponivel. Nunca
// sao enviados pelo APK como regra de negocio.
export const DEFAULT_QUOTA_POLICY = Object.freeze({
  freeDailyBase: 5,
  rewardedBonusLimit: 5,
  premiumMonthlyLimit: 300,
  freeSavedRecipesLimit: 20
});

export function resolveQuotaPolicy(values, fallback = DEFAULT_QUOTA_POLICY) {
  return {
    freeDailyBase: positiveInt(values?.free_daily_base, fallback.freeDailyBase),
    rewardedBonusLimit: positiveInt(values?.rewarded_bonus_limit, fallback.rewardedBonusLimit),
    premiumMonthlyLimit: positiveInt(values?.premium_monthly_limit, fallback.premiumMonthlyLimit),
    freeSavedRecipesLimit: positiveInt(values?.free_saved_recipes_limit, fallback.freeSavedRecipesLimit)
  };
}

export function dailyPeriodKey(date, timeZone = "America/Sao_Paulo") {
  return new Intl.DateTimeFormat("en-CA", {
    timeZone,
    year: "numeric",
    month: "2-digit",
    day: "2-digit"
  }).format(date);
}

export function monthlyPeriodKey(date, timeZone = "America/Sao_Paulo") {
  const parts = new Intl.DateTimeFormat("en", {
    timeZone,
    year: "numeric",
    month: "2-digit"
  }).formatToParts(date);
  const value = type => parts.find(part => part.type === type)?.value;
  return `${value("year")}-${value("month")}`;
}

export function resolvePlan(entitlement, nowMillis) {
  const expiresAt = entitlement?.premiumExpiresAt;
  const expiresAtMillis = typeof expiresAt === "number"
    ? expiresAt
    : typeof expiresAt?.toMillis === "function" ? expiresAt.toMillis() : 0;
  return entitlement?.plan === "PREMIUM" && expiresAtMillis > nowMillis
    ? "PREMIUM"
    : "FREE";
}

export function createQuotaManager({ runTransaction, usageRef, entitlementRef, now, timeZone, policy }) {
  const limits = resolveQuotaPolicy(policy);
  const freeDailyMax = limits.freeDailyBase + limits.rewardedBonusLimit;
  return {
    async reserveAdaptation(uid) {
      let result;
      await runTransaction(async tx => {
        const nowDate = now();
        const nowMillis = nowDate.getTime();
        const [usageSnap, entitlementSnap] = await Promise.all([
          tx.get(usageRef(uid)),
          tx.get(entitlementRef(uid))
        ]);
        const current = usageSnap.exists ? usageSnap.data() : {};
        const entitlement = entitlementSnap.exists ? entitlementSnap.data() : {};
        const plan = resolvePlan(entitlement, nowMillis);
        const dailyKey = dailyPeriodKey(nowDate, timeZone);
        const monthlyKey = monthlyPeriodKey(nowDate, timeZone);
        const next = normalizedUsage(current, dailyKey, monthlyKey);

        let reservation;
        if (plan === "PREMIUM") {
          if (next.premiumMonthlyUsed >= limits.premiumMonthlyLimit) {
            throw new RateLimitError("premium_monthly", limits.premiumMonthlyLimit, "Limite mensal Premium atingido.");
          }
          next.premiumMonthlyUsed += 1;
          reservation = "PREMIUM_MONTHLY";
        } else if (next.freeBaseUsed < limits.freeDailyBase) {
          next.freeBaseUsed += 1;
          reservation = "FREE_BASE";
        } else if (next.rewardedGranted > next.rewardedConsumed) {
          next.rewardedConsumed += 1;
          reservation = "REWARDED";
        } else if (next.rewardedGranted < limits.rewardedBonusLimit) {
          throw new RateLimitError("free_daily_limit", limits.freeDailyBase, "Assista a um anuncio para liberar mais uma adaptacao.");
        } else {
          throw new RateLimitError("rewarded_limit", freeDailyMax, "Limite diario de adaptacoes atingido.");
        }

        tx.set(usageRef(uid), next);
        result = { usage: toUsageState(plan, next, dailyKey, monthlyKey, limits), reservation };
      });
      return result;
    },

    async releaseAdaptation(uid, reservation) {
      await runTransaction(async tx => {
        const nowDate = now();
        const [usageSnap] = await Promise.all([tx.get(usageRef(uid))]);
        if (!usageSnap.exists) return;
        const dailyKey = dailyPeriodKey(nowDate, timeZone);
        const monthlyKey = monthlyPeriodKey(nowDate, timeZone);
        const next = normalizedUsage(usageSnap.data(), dailyKey, monthlyKey);
        if (reservation === "PREMIUM_MONTHLY") {
          next.premiumMonthlyUsed = Math.max(0, next.premiumMonthlyUsed - 1);
        } else if (reservation === "REWARDED") {
          next.rewardedConsumed -= 1;
        } else if (reservation === "FREE_BASE") {
          next.freeBaseUsed = Math.max(0, next.freeBaseUsed - 1);
        }
        tx.set(usageRef(uid), next);
      });
    },

    async grantRewardedCredit(uid, rewardEventId) {
      if (typeof rewardEventId !== "string" || !rewardEventId.trim()) {
        throw new Error("reward_event_id obrigatorio");
      }
      let usage;
      await runTransaction(async tx => {
        const nowDate = now();
        const nowMillis = nowDate.getTime();
        const [usageSnap, entitlementSnap] = await Promise.all([
          tx.get(usageRef(uid)),
          tx.get(entitlementRef(uid))
        ]);
        const current = usageSnap.exists ? usageSnap.data() : {};
        const plan = resolvePlan(entitlementSnap.exists ? entitlementSnap.data() : {}, nowMillis);
        const dailyKey = dailyPeriodKey(nowDate, timeZone);
        const monthlyKey = monthlyPeriodKey(nowDate, timeZone);
        const next = normalizedUsage(current, dailyKey, monthlyKey);
        const events = Array.isArray(next.rewardEventIds) ? next.rewardEventIds : [];

        if (plan !== "FREE") {
          throw new RateLimitError("premium", limits.premiumMonthlyLimit, "Premium nao usa anuncios recompensados.");
        }
        if (events.includes(rewardEventId)) {
          usage = toUsageState(plan, next, dailyKey, monthlyKey, limits);
          return;
        }
        if (next.freeBaseUsed < limits.freeDailyBase || next.rewardedGranted > next.rewardedConsumed) {
          throw new RateLimitError("rewarded_not_available", limits.freeDailyBase, "A recompensa ainda nao esta disponivel.");
        }
        if (next.rewardedGranted >= limits.rewardedBonusLimit) {
          throw new RateLimitError("rewarded_limit", freeDailyMax, "Limite diario de adaptacoes atingido.");
        }
        next.rewardedGranted += 1;
        next.rewardEventIds = [...events, rewardEventId].slice(-limits.rewardedBonusLimit);
        tx.set(usageRef(uid), next);
        usage = toUsageState(plan, next, dailyKey, monthlyKey, limits);
      });
      return usage;
    },

    async getUsage(uid) {
      let usage;
      await runTransaction(async tx => {
        const nowDate = now();
        const nowMillis = nowDate.getTime();
        const [usageSnap, entitlementSnap] = await Promise.all([
          tx.get(usageRef(uid)),
          tx.get(entitlementRef(uid))
        ]);
        const dailyKey = dailyPeriodKey(nowDate, timeZone);
        const monthlyKey = monthlyPeriodKey(nowDate, timeZone);
        const next = normalizedUsage(usageSnap.exists ? usageSnap.data() : {}, dailyKey, monthlyKey);
        const plan = resolvePlan(entitlementSnap.exists ? entitlementSnap.data() : {}, nowMillis);
        if (!usageSnap.exists || JSON.stringify(next) !== JSON.stringify(usageSnap.data())) {
          tx.set(usageRef(uid), next);
        }
        usage = toUsageState(plan, next, dailyKey, monthlyKey, limits);
      });
      return usage;
    }
  };
}

function normalizedUsage(current, dailyKey, monthlyKey) {
  const dailyChanged = current.dailyKey !== dailyKey;
  const monthlyChanged = current.monthlyKey !== monthlyKey;
  return {
    dailyKey,
    freeBaseUsed: dailyChanged ? 0 : numberOrZero(current.freeBaseUsed),
    rewardedGranted: dailyChanged ? 0 : numberOrZero(current.rewardedGranted),
    rewardedConsumed: dailyChanged ? 0 : numberOrZero(current.rewardedConsumed),
    rewardEventIds: dailyChanged ? [] : Array.isArray(current.rewardEventIds) ? current.rewardEventIds : [],
    monthlyKey,
    premiumMonthlyUsed: monthlyChanged ? 0 : numberOrZero(current.premiumMonthlyUsed)
  };
}

function numberOrZero(value) {
  return Number.isInteger(value) && value > 0 ? value : 0;
}

function positiveInt(value, fallback) {
  const parsed = Number(value);
  return Number.isInteger(parsed) && parsed > 0 ? parsed : fallback;
}

function toUsageState(plan, usage, dailyKey, monthlyKey, limits) {
  const freeDailyMax = limits.freeDailyBase + limits.rewardedBonusLimit;
  const adaptations = plan === "PREMIUM"
    ? {
        remaining: Math.max(0, limits.premiumMonthlyLimit - usage.premiumMonthlyUsed),
        limit: limits.premiumMonthlyLimit,
        period: "MONTHLY",
        periodKey: monthlyKey,
        rewardedAvailable: false,
        rewardedRemainingToday: 0
      }
    : {
        // Somente creditos ja liberados entram no saldo exibido. O bonus via
        // Rewarded e capacidade potencial ate que a recompensa seja validada.
        remaining: Math.max(0, limits.freeDailyBase - usage.freeBaseUsed) +
          Math.max(0, usage.rewardedGranted - usage.rewardedConsumed),
        limit: freeDailyMax,
        period: "DAILY",
        periodKey: dailyKey,
        rewardedAvailable:
          usage.freeBaseUsed >= limits.freeDailyBase &&
          usage.rewardedGranted === usage.rewardedConsumed &&
          usage.rewardedGranted < limits.rewardedBonusLimit,
        rewardedRemainingToday: Math.max(0, limits.rewardedBonusLimit - usage.rewardedGranted)
      };
  return {
    plan,
    adaptations,
    savedRecipes: {
      limit: plan === "PREMIUM" ? null : limits.freeSavedRecipesLimit
    },
    policy: {
      freeDailyBase: limits.freeDailyBase,
      rewardedBonusLimit: limits.rewardedBonusLimit,
      freeDailyMax,
      premiumMonthlyLimit: limits.premiumMonthlyLimit,
      freeSavedRecipesLimit: limits.freeSavedRecipesLimit
    }
  };
}
