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
  "item_name_text": "farinha de trigo 2 copos",
  "quantity_text": "1 e 1/2 xicara farinha",
  "target": {
    "profile": "specific_unit",
    "dry_ingredients": "g",
    "liquids": "g",
    "temperature": "fahrenheit",
    "pan_size": "inches",
    "output_language_tag": "pt-BR",
    "specific_unit": "g"
  },
  "language_tag": "pt-BR"
}
```

`profile` define defaults regionais, mas as preferencias explicitas do usuario prevalecem. Em item avulso, `specific_unit` permite pedir `g`, `ml`, `oz`, `fl_oz`, `cup`, `tbsp` ou `tsp`. O backend ainda aceita `target` legado como string e normaliza para o contrato novo.

Quando `item_name_text` e `quantity_text` forem enviados, o backend instrui a IA a usar o primeiro como fonte do ingrediente e o segundo como fonte da quantidade/unidade. Medidas acidentais no nome e nomes acidentais na quantidade devem ser ignorados.

Retorna JSON `recipe-ai-v1`.
