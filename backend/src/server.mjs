import http from "node:http";
import { adaptRecipeWithGemini } from "../../functions/src/gemini.mjs";
import { validateRecipeContract } from "../../functions/src/schema.mjs";

const port = Number(process.env.PORT || 8787);

const server = http.createServer(async (req, res) => {
  setCorsHeaders(res);
  if (req.method === "OPTIONS") {
    res.writeHead(204);
    res.end();
    return;
  }

  if (req.method === "GET" && req.url === "/health") {
    sendJson(res, 200, { ok: true });
    return;
  }

  if (req.method !== "POST" || req.url !== "/v1/recipes/adapt") {
    sendJson(res, 404, { error: "Endpoint nao encontrado." });
    return;
  }

  try {
    const request = JSON.parse(await readBody(req));
    if (!request.input_text || typeof request.input_text !== "string") {
      sendJson(res, 400, { error: "input_text e obrigatorio." });
      return;
    }

    const recipe = await adaptRecipeWithGemini(request);
    const errors = validateRecipeContract(recipe);
    if (errors.length > 0) {
      sendJson(res, 502, { error: "Resposta IA fora do contrato.", details: errors });
      return;
    }

    sendJson(res, 200, recipe);
  } catch (error) {
    sendJson(res, 500, { error: error.message || "Erro interno." });
  }
});

server.listen(port, () => {
  console.log(`Receita na Medida backend listening on http://localhost:${port}`);
});

function readBody(req) {
  return new Promise((resolve, reject) => {
    let body = "";
    req.setEncoding("utf8");
    req.on("data", chunk => {
      body += chunk;
      if (body.length > 1_000_000) {
        reject(new Error("Payload muito grande."));
        req.destroy();
      }
    });
    req.on("end", () => resolve(body));
    req.on("error", reject);
  });
}

function sendJson(res, status, payload) {
  res.writeHead(status, { "Content-Type": "application/json; charset=utf-8" });
  res.end(JSON.stringify(payload));
}

function setCorsHeaders(res) {
  res.setHeader("Access-Control-Allow-Origin", "*");
  res.setHeader("Access-Control-Allow-Headers", "Content-Type");
  res.setHeader("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
}
