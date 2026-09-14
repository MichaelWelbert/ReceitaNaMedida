export const SCHEMA_VERSION = "recipe-ai-v1";

const targetSchema = {
  type: "OBJECT",
  required: ["profile", "dry_ingredients", "liquids", "temperature", "pan_size", "output_language_tag"],
  propertyOrdering: ["profile", "dry_ingredients", "liquids", "temperature", "pan_size", "output_language_tag", "specific_unit"],
  properties: {
    profile: { type: "STRING" },
    dry_ingredients: { type: "STRING" },
    liquids: { type: "STRING" },
    temperature: { type: "STRING" },
    pan_size: { type: "STRING" },
    output_language_tag: { type: "STRING" },
    specific_unit: { type: "STRING", nullable: true }
  }
};

export const geminiRecipeSchema = {
  type: "OBJECT",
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
  propertyOrdering: [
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
    schema_version: { type: "STRING", enum: [SCHEMA_VERSION] },
    title: { type: "STRING", nullable: true },
    target: targetSchema,
    groups: {
      type: "ARRAY",
      minItems: 1,
      items: {
        type: "OBJECT",
        required: ["name", "items"],
        propertyOrdering: ["name", "items"],
        properties: {
          name: { type: "STRING" },
          items: {
            type: "ARRAY",
            minItems: 1,
            items: {
              type: "OBJECT",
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
              propertyOrdering: [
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
                id: { type: "STRING" },
                original_text: { type: "STRING" },
                name: { type: "STRING" },
                normalized_quantity: { type: "NUMBER", nullable: true },
                normalized_unit: { type: "STRING", nullable: true },
                converted_quantity: { type: "NUMBER", nullable: true },
                converted_unit: { type: "STRING", nullable: true },
                approximate: { type: "BOOLEAN" },
                optional: { type: "BOOLEAN" },
                alternatives: {
                  type: "ARRAY",
                  items: {
                    type: "OBJECT",
                    required: ["original_text", "converted_quantity", "converted_unit", "approximate"],
                    propertyOrdering: ["original_text", "converted_quantity", "converted_unit", "approximate"],
                    properties: {
                      original_text: { type: "STRING" },
                      converted_quantity: { type: "NUMBER", nullable: true },
                      converted_unit: { type: "STRING", nullable: true },
                      approximate: { type: "BOOLEAN" }
                    }
                  }
                },
                confidence: { type: "STRING", enum: ["high", "medium", "low"] },
                review_reason: { type: "STRING", nullable: true }
              }
            }
          }
        }
      }
    },
    preparation: {
      type: "OBJECT",
      nullable: true,
      required: ["original_text", "adapted_text"],
      propertyOrdering: ["original_text", "adapted_text"],
      properties: {
        original_text: { type: "STRING", nullable: true },
        adapted_text: { type: "STRING", nullable: true }
      }
    },
    metadata: {
      type: "OBJECT",
      nullable: true,
      required: ["pan", "oven_temperature_c", "bake_time_minutes_min", "bake_time_minutes_max"],
      propertyOrdering: ["pan", "oven_temperature_c", "bake_time_minutes_min", "bake_time_minutes_max"],
      properties: {
        pan: { type: "STRING", nullable: true },
        oven_temperature_c: { type: "INTEGER", nullable: true },
        bake_time_minutes_min: { type: "INTEGER", nullable: true },
        bake_time_minutes_max: { type: "INTEGER", nullable: true }
      }
    },
    review_required: { type: "BOOLEAN" },
    review_items: {
      type: "ARRAY",
      items: {
        type: "OBJECT",
        required: ["item_id", "reason"],
        propertyOrdering: ["item_id", "reason"],
        properties: {
          item_id: { type: "STRING" },
          reason: { type: "STRING" }
        }
      }
    }
  }
};

export function validateRecipeContract(recipe) {
  const errors = [];
  if (!recipe || typeof recipe !== "object") errors.push("Resposta vazia.");
  if (recipe?.schema_version !== SCHEMA_VERSION) errors.push("Schema nao suportado.");
  if (!recipe?.target || typeof recipe.target !== "object") errors.push("Destino aplicado ausente.");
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
