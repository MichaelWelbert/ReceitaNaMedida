export const APP_DOC_ID = "_app";

export class RateLimitError extends Error {
  constructor(scope, limit, message) {
    super(message);
    this.name = "RateLimitError";
    this.scope = scope;
    this.limit = limit;
  }
}

export function dayKey(date, timeZone) {
  // en-CA formata como YYYY-MM-DD, que ordena e compara como string.
  return new Intl.DateTimeFormat("en-CA", {
    timeZone,
    year: "numeric",
    month: "2-digit",
    day: "2-digit"
  }).format(date);
}

export function nextCount(doc, day) {
  if (!doc || doc.day !== day) return 1;
  return (doc.count ?? 0) + 1;
}

export function createRateLimiter({ runTransaction, docRef, limits, now, timeZone = "America/Sao_Paulo" }) {
  return {
    async reserve(uid) {
      const day = dayKey(now(), timeZone);

      await runTransaction(async tx => {
        const appSnap = await tx.get(docRef(APP_DOC_ID));
        const userSnap = await tx.get(docRef(uid));

        const appDoc = appSnap.exists ? appSnap.data() : undefined;
        const userDoc = userSnap.exists ? userSnap.data() : undefined;

        const appNext = nextCount(appDoc, day);
        if (appNext > limits.perApp) {
          throw new RateLimitError("app", limits.perApp, "Cota diaria do app atingida.");
        }

        const userNext = nextCount(userDoc, day);
        if (userNext > limits.perUser) {
          throw new RateLimitError("user", limits.perUser, "Limite diario da instalacao atingido.");
        }

        tx.set(docRef(APP_DOC_ID), { day, count: appNext });
        tx.set(docRef(uid), { day, count: userNext });
      });
    },

    async release(uid) {
      const day = dayKey(now(), timeZone);

      await runTransaction(async tx => {
        const appSnap = await tx.get(docRef(APP_DOC_ID));
        const userSnap = await tx.get(docRef(uid));

        const appDoc = appSnap.exists ? appSnap.data() : undefined;
        const userDoc = userSnap.exists ? userSnap.data() : undefined;

        // Devolver credito de um dia que ja virou mexeria num contador que nao
        // foi o incrementado; nesse caso nao ha o que devolver.
        if (appDoc?.day === day) {
          tx.set(docRef(APP_DOC_ID), { day, count: Math.max(0, (appDoc.count ?? 0) - 1) });
        }
        if (userDoc?.day === day) {
          tx.set(docRef(uid), { day, count: Math.max(0, (userDoc.count ?? 0) - 1) });
        }
      });
    }
  };
}
