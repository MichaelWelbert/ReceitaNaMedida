export const SCHEMA_VERSION = "recipe-ai-v1";

export const recipeJsonSchema = {
  type: "object",
  additionalProperties: false,
  required: [
    "schema_version",
    "title",
    "target",
    "groups",
    "preparation",
    "metadata",
    "review_required",
    "review_items"
  ],
  properties: {
    schema_version: { type: "string", const: SCHEMA_VERSION },
    title: { type: ["string", "null"] },
    target: { type: "string" },
    groups: {
      type: "array",
      minItems: 1,
      items: {
        type: "object",
        additionalProperties: false,
        required: ["name", "items"],
        properties: {
          name: { type: "string" },
          items: {
            type: "array",
            minItems: 1,
            items: {
              type: "object",
              additionalProperties: false,
              required: [
                "id",
                "original_text",
                "name",
                "normalized_quantity",
                "normalized_unit",
                "converted_quantity",
                "converted_unit",
                "approximate",
                "optional",
                "alternatives",
                "confidence",
                "review_reason"
              ],
              properties: {
                id: { type: "string" },
                original_text: { type: "string" },
                name: { type: "string" },
                normalized_quantity: { type: ["number", "null"] },
                normalized_unit: { type: ["string", "null"] },
                converted_quantity: { type: ["number", "null"] },
                converted_unit: { type: ["string", "null"] },
                approximate: { type: "boolean" },
                optional: { type: "boolean" },
                alternatives: {
                  type: "array",
                  items: {
                    type: "object",
                    additionalProperties: false,
                    required: ["original_text", "converted_quantity", "converted_unit", "approximate"],
                    properties: {
                      original_text: { type: "string" },
                      converted_quantity: { type: ["number", "null"] },
                      converted_unit: { type: ["string", "null"] },
                      approximate: { type: "boolean" }
                    }
                  }
                },
                confidence: { type: "string", enum: ["high", "medium", "low"] },
                review_reason: { type: ["string", "null"] }
              }
            }
          }
        }
      }
    },
    preparation: {
      type: ["object", "null"],
      additionalProperties: false,
      required: ["original_text", "adapted_text"],
      properties: {
        original_text: { type: ["string", "null"] },
        adapted_text: { type: ["string", "null"] }
      }
    },
    metadata: {
      type: ["object", "null"],
      additionalProperties: false,
      required: ["pan", "oven_temperature_c", "bake_time_minutes_min", "bake_time_minutes_max"],
      properties: {
        pan: { type: ["string", "null"] },
        oven_temperature_c: { type: ["integer", "null"] },
        bake_time_minutes_min: { type: ["integer", "null"] },
        bake_time_minutes_max: { type: ["integer", "null"] }
      }
    },
    review_required: { type: "boolean" },
    review_items: {
      type: "array",
      items: {
        type: "object",
        additionalProperties: false,
        required: ["item_id", "reason"],
        properties: {
          item_id: { type: "string" },
          reason: { type: "string" }
        }
      }
    }
  }
};

export function validateRecipeContract(recipe) {
  const errors = [];
  if (!recipe || typeof recipe !== "object") errors.push("Resposta vazia.");
  if (recipe?.schema_version !== SCHEMA_VERSION) errors.push("Schema nao suportado.");
  if (!Array.isArray(recipe?.groups) || recipe.groups.length === 0) errors.push("Sem grupos.");
  for (const group of recipe?.groups ?? []) {
    if (!Array.isArray(group.items) || group.items.length === 0) errors.push(`Grupo ${group.name ?? ""} sem itens.`);
    for (const item of group.items ?? []) {
      if (!item.id) errors.push("Item sem id.");
      if (!item.original_text) errors.push(`Item ${item.id ?? ""} sem texto original.`);
      if (!item.name) errors.push(`Item ${item.id ?? ""} sem nome.`);
      if (item.converted_quantity != null && (!Number.isFinite(item.converted_quantity) || item.converted_quantity < 0)) {
        errors.push(`Item ${item.id ?? ""} com quantidade invalida.`);
      }
      if (item.confidence === "low" && !item.review_reason) {
        errors.push(`Item ${item.id ?? ""} com baixa confianca sem motivo.`);
      }
    }
  }
  return errors;
}
