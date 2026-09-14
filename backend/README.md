# Receita na Medida Backend

Endpoint local que protege a chave da IA fora do APK.

## Rodar localmente

```bash
export OPENAI_API_KEY="sua-chave"
export OPENAI_MODEL="gpt-5"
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
  "input_type": "text",
  "target": "grams_and_ml",
  "language_tag": "pt-BR"
}
```

Retorna JSON `recipe-ai-v1`.
