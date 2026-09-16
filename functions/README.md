# Receita na Medida Functions

Cloud Function que adapta receitas com o Gemini, mantendo a chave fora do APK.

## Rodar no emulador

```bash
npm install --prefix functions
firebase emulators:start --only functions
```

A chave local vem de `functions/.env.local`, fora do git:

```text
GEMINI_API_KEY=sua-chave
GEMINI_MODELS=gemini-3.6-flash,gemini-3.5-flash-lite,gemini-3.5-flash
```

O build debug do Android aponta o SDK ao emulador automaticamente.

## Function

Callable `adaptRecipe`, regiao `southamerica-east1`, App Check obrigatorio.

Entrada e saida usam o mesmo envelope:

```json
{ "payload": "<json string>" }
```

O JSON de entrada e o request `recipe-ai-v1` descrito em
`docs/16-ai-request-architecture.md`. A saida e a receita estruturada.

## Testes

```bash
npm test --prefix functions
```

Nenhum teste chama o Gemini de verdade.
