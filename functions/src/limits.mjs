export function resolveLimits(values, fallback) {
  return {
    perUser: positiveInt(values?.max_per_user) ?? fallback.perUser,
    perApp: positiveInt(values?.max_per_app) ?? fallback.perApp
  };
}

function positiveInt(value) {
  return Number.isInteger(value) && value > 0 ? value : null;
}
