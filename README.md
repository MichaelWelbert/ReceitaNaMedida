# Receita na Medida

App Android para adaptar medidas culinarias com arquitetura IA-first.

O app recebe entrada livre, chama um endpoint controlado pelo projeto, valida uma resposta estruturada `recipe-ai-v1` e apresenta a receita adaptada. A chave de IA fica somente no backend.

O destino de adaptacao combina um perfil culinario com preferencias do usuario. Ex.: perfil EUA com ingredientes secos em gramas porque a pessoa tem balanca, liquidos em ml, temperatura em Fahrenheit e forma em inches.

Na experiencia do app, essas preferencias sao escolhidas antes dos fluxos principais. Conversao rapida usa `minhas preferencias` por padrao, mas permite escolher outra unidade para um item especifico.

## Estrutura

- `app/`: aplicativo Android Compose.
- `functions/`: Cloud Function que adapta receitas com o Gemini (caminho atual).
- `backend/`: endpoint Node local para chamar o provedor de IA; caminho legado mantido durante a transicao, sai quando a Function for validada.
- `docs/`: visao, arquitetura, roadmap e regras.
- `specs/`: specs e ADRs vigentes.
- `catalog/`: historico de curadoria do MVP local antigo; nao orienta mais o fluxo principal.

## Rodar Functions

O build debug do app tem `USE_CLOUD_FUNCTIONS=true` e `USE_FUNCTIONS_EMULATOR=true`, entao conversa com o emulador de Functions em `http://10.0.2.2:5001`, que no emulador Android acessa o `localhost` da maquina.

Instrucoes completas em `functions/README.md`.

## Firebase

O arquivo `app/google-services.json` nao vai para o git. Baixe o seu em
Firebase Console > Configuracoes do projeto > app Android `br.com.receitanamedida`,
ou copie `app/google-services.json.example` e preencha os valores.

Sem esse arquivo o build falha com `File google-services.json is missing`.

## Rodar Android

Requisitos:

- Android Studio com SDK instalado.
- JDK 17 ou superior.

Comandos:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

APK debug:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Status Atual

Implementado:

- contrato Kotlin `recipe-ai-v1`;
- parser e validador local da resposta IA;
- cliente HTTP Android para o endpoint;
- backend Node com Gemini API e Structured Outputs;
- UI IA-first conectada ao ViewModel;
- persistencia local mantida para historico/rascunho/preferencias.

Ainda pendente:

- endurecer schema com corpus real;
- salvar snapshots adaptados no historico;
- ajustes locais reais de escala sobre a resposta IA;
- deploy do backend;
- foto, screenshot e PDF.

## Leitura Recomendada

1. `docs/00-project-vision.md`
2. `docs/02-mvp-scope.md`
3. `docs/06-architecture-android.md`
4. `docs/10-implementation-roadmap.md`
5. `specs/decisions/adr-0031-ai-recipe-interpretation.md`
6. `specs/decisions/adr-0032-local-post-processing-after-ai.md`
