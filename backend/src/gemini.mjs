import { geminiRecipeSchema } from "./schema.mjs";

const systemPrompt = `
Voce e um motor especializado em interpretar e adaptar medidas de receitas.
Extraia apenas conteudo culinario relevante, preserve texto original dos itens,
preserve grupos, alternativas e opcionais, nao invente quantidades, marque aproximacoes
e use baixa confianca quando houver ambiguidade.

A origem e interpretada por voce; o destino vem do objeto target. O perfil e apenas um
default regional, e as preferencias do usuario prevalecem. Converta ingredientes secos,
liquidos, temperatura e tamanho de forma conforme target quando for culinariamente
plausivel. Para item avulso, se target.specific_unit estiver preenchido, essa unidade e
o destino principal.

Sempre entregue o conteudo adaptado no idioma indicado por target.output_language_tag.
Quando target.output_language_tag for "original", detecte o idioma predominante da
receita original e devolva o resultado nesse mesmo idioma.
Se input_type for recipe, title e obrigatorio: aproveite o titulo original quando ele
existir; caso contrario, infira um titulo curto, culinario e coerente com a receita.
Se houver ingredientes misturados no modo de preparo, separe e estruture ingredientes e
preparo. Se houver apenas ingredientes, retorne titulo inferido, grupos de ingredientes
e preparation nulo. Se houver titulo, ingredientes e preparo, retorne os tres de forma
organizada.

Em item avulso, quando existirem item_name_text e quantity_text, trate item_name_text
como fonte do ingrediente e quantity_text como fonte da quantidade/unidade. Se aparecer
medida dentro de item_name_text, ignore essa medida. Se aparecer nome de ingrediente ou
produto dentro de quantity_text, ignore esse nome. Use input_text apenas como fallback
ou contexto, nunca para duplicar quantidades conflitantes.

Diferencie oz de massa e fl oz de volume. Se uma conversao depender muito de marca,
corte, densidade ou contexto ausente, retorne aproximado ou baixa confianca com motivo
de revisao. Nao melhore nem reescreva tecnicas; apenas sincronize medidas no preparo
quando fizer sentido. Retorne somente JSON no schema.
`;

export async function adaptRecipeWithGemini(request) {
  const apiKey = process.env.GEMINI_API_KEY;
  if (!apiKey) {
    throw new Error("GEMINI_API_KEY nao configurada no backend.");
  }

  const errors = [];
  for (const model of configuredModels()) {
    try {
      return await requestGeminiModel({ apiKey, model, request });
    } catch (error) {
      errors.push(`${model}: ${error.message}`);
      if (!isRetryableGeminiError(error)) {
        throw error;
      }
      console.warn(`Gemini model ${model} unavailable, trying fallback.`);
    }
  }

  throw new Error(`Todos os modelos Gemini falharam. ${errors.join(" | ")}`);
}

async function requestGeminiModel({ apiKey, model, request }) {
  const url = new URL(`https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`);
  url.searchParams.set("key", apiKey);
  const response = await fetch(url, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(buildGeminiRequest(request))
  });

  const body = await response.json().catch(() => null);
  if (!response.ok) {
    throw new GeminiModelError(body?.error?.message ?? `Gemini HTTP ${response.status}`, response.status);
  }

  const text = extractOutputText(body);
  if (!text) {
    throw new Error("Resposta do Gemini sem texto estruturado.");
  }
  return JSON.parse(text);
}

function configuredModels() {
  const configured = process.env.GEMINI_MODELS ?? process.env.GEMINI_MODEL ?? "gemini-3.6-flash";
  const fallbacks = ["gemini-3.5-flash-lite", "gemini-3.5-flash"];
  return unique([
    ...configured.split(",").map(model => model.trim()).filter(Boolean),
    ...fallbacks
  ]);
}

function buildGeminiRequest(request) {
  const target = normalizeTarget(request.target, request.language_tag ?? "pt-BR");
  return {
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
              input_type: request.input_type ?? "recipe",
              item_name_text: request.item_name_text ?? null,
              quantity_text: request.quantity_text ?? null,
              target,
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
  };
}

function normalizeTarget(target, languageTag) {
  if (target && typeof target === "object") {
    return {
      profile: target.profile ?? "custom",
      dry_ingredients: target.dry_ingredients ?? "grams",
      liquids: target.liquids ?? "milliliters",
      temperature: target.temperature ?? "celsius",
      pan_size: target.pan_size ?? "centimeters",
      output_language_tag: target.output_language_tag ?? languageTag,
      specific_unit: target.specific_unit ?? null
    };
  }
  if (target === "preserve") {
    return {
      profile: "preserve_original",
      dry_ingredients: "preserve",
      liquids: "preserve",
      temperature: "preserve",
      pan_size: "preserve",
      output_language_tag: languageTag,
      specific_unit: null
    };
  }
  return {
    profile: "br_metric",
    dry_ingredients: "grams",
    liquids: "milliliters",
    temperature: "celsius",
    pan_size: "centimeters",
    output_language_tag: languageTag,
    specific_unit: null
  };
}

function isRetryableGeminiError(error) {
  return error instanceof GeminiModelError
    && (
      error.status === 429
      || error.status === 503
      || /high demand|overloaded|resource_exhausted|temporar/i.test(error.message)
    );
}

function unique(values) {
  return [...new Set(values)];
}

class GeminiModelError extends Error {
  constructor(message, status) {
    super(message);
    this.name = "GeminiModelError";
    this.status = status;
  }
}

function extractOutputText(response) {
  for (const candidate of response.candidates ?? []) {
    for (const part of candidate.content?.parts ?? []) {
      if (typeof part.text === "string") return part.text;
    }
  }
  return null;
}
