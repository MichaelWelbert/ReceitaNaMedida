# Receita na Medida Backend

Endpoint local que protege a chave da IA fora do APK.

## Rodar localmente

```bash
export GEMINI_API_KEY="sua-chave"
export GEMINI_MODELS="gemini-3.6-flash,gemini-3.5-flash-lite,gemini-3.5-flash"
npm run dev --prefix backend
```

O Android debug aponta para:

```text
http://10.0.2.2:8787
```

No simulador Android, `10.0.2.2` acessa o `localhost` da maquina.

## Endpoint

```http
POST /v1/recipes/adapt
Content-Type: application/json
```

Body:

```json
{
  "input_text": "1 e 1/2 xicara de farinha",
  "input_type": "single_item",
  "target": {
    "profile": "us_culinary",
    "dry_ingredients": "grams",
    "liquids": "milliliters",
    "temperature": "fahrenheit",
    "pan_size": "inches",
    "output_language_tag": "pt-BR"
  },
  "language_tag": "pt-BR"
}
```

`profile` define defaults regionais, mas as preferencias explicitas do usuario prevalecem. O backend ainda aceita `target` legado como string e normaliza para o contrato novo.

Retorna JSON `recipe-ai-v1`.
