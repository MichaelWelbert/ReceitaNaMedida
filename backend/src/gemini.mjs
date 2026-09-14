import { geminiRecipeSchema } from "./schema.mjs";

const systemPrompt = `
Voce e um motor especializado em interpretar e adaptar medidas de receitas.
Extraia apenas conteudo culinario relevante, preserve texto original dos itens,
preserve grupos, alternativas e opcionais, nao invente quantidades, marque aproximacoes
e use baixa confianca quando houver ambiguidade. Nao melhore nem reescreva tecnicas;
apenas sincronize medidas no preparo quando fizer sentido. Retorne somente JSON no schema.
`;

export async function adaptRecipeWithGemini(request) {
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    throw new Error("GEMINI_API_KEY nao configurada no backend.");
  }

  const model = process.env.GEMINI_MODEL || "gemini-3.6-flash";
  const url = new URL(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`);
  url.searchParams.set("key", apiKey);

  const response = await fetch(url, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify({
      system_instruction: {
        parts: [{ text: systemPrompt }]
      },
      contents: [
        {
          role: "user",
          parts: [
            {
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
      generationConfig: {
        response_mime_type: "application/json",
        response_schema: geminiRecipeSchema
      }
    })
  });

  const body = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(body?.error?.message ?? `Gemini HTTP ${response.status}`);
  }

  const text = extractOutputText(body);
  if (!text) {
    throw new Error("Resposta do Gemini sem texto estruturado.");
  }
  return JSON.parse(text);
}

function extractOutputText(response) {
  for (const candidate of response.candidates ?? []) {
    for (const part of candidate.content?.parts ?? []) {
      if (typeof part.text === "string") return part.text;
    }
  }
  return null;
}
