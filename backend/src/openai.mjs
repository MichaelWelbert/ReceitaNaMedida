import { recipeJsonSchema } from "./schema.mjs";

const systemPrompt = `
Voce e um motor especializado em interpretar e adaptar medidas de receitas.
Extraia apenas conteudo culinario relevante, preserve texto original dos itens,
preserve grupos, alternativas e opcionais, nao invente quantidades, marque aproximacoes
e use baixa confianca quando houver ambiguidade. Nao melhore nem reescreva tecnicas;
apenas sincronize medidas no preparo quando fizer sentido. Retorne somente JSON no schema.
`;

export async function adaptRecipeWithOpenAI(request) {
  const apiKey = process.env.OPENAI_API_KEY;
  if (!apiKey) {
    throw new Error("OPENAI_API_KEY nao configurada no backend.");
  }

  const model = process.env.OPENAI_MODEL || "gpt-5";
  const response = await fetch("https://api.openai.com/v1/responses", {
    method: "POST",
    headers: {
      Authorization: `Bearer ${apiKey}`,
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      model,
      instructions: systemPrompt,
      input: [
        {
          role: "user",
          content: [
            {
              type: "input_text",
              text: JSON.stringify({
                input_text: request.input_text,
                input_type: request.input_type ?? "text",
                target: request.target ?? "grams_and_ml",
                language_tag: request.language_tag ?? "pt-BR"
              })
            }
          ]
        }
      ],
      text: {
        format: {
          type: "json_schema",
          name: "recipe_ai_v1",
          strict: true,
          schema: recipeJsonSchema
        }
      }
    })
  });

  const body = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(body?.error?.message ?? `OpenAI HTTP ${response.status}`);
  }

  const text = extractOutputText(body);
  if (!text) {
    throw new Error("Resposta do modelo sem texto estruturado.");
  }
  return JSON.parse(text);
}

function extractOutputText(response) {
  if (typeof response.output_text === "string") return response.output_text;
  for (const output of response.output ?? []) {
    for (const content of output.content ?? []) {
      if (typeof content.text === "string") return content.text;
    }
  }
  return null;
}
