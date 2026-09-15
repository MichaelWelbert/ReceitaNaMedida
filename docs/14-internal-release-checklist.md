# Checklist de Release Interno

Status: substituido como checklist principal pela migracao IA-first.

Este checklist documenta o ultimo build testavel do MVP local. Ele nao representa mais o criterio final de produto depois da ADR-0031.

## Build Local Atual

- `node catalog/validate.mjs`
- `./gradlew testDebugUnitTest`
- `./gradlew assembleDebug`

APK debug:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## O Que Este Build Prova

- Projeto Android abre e compila.
- Base Compose, Hilt, Room/DataStore e ViewModels existe.
- Motor local legado ainda existia neste build historico.
- App e testavel em dispositivo como MVP tecnico local.

## O Que Nao Prova Mais

- Qualidade de interpretacao IA.
- Schema final de receita adaptada.
- Endpoint controlado.
- Fluxo IA-first de 5 telas.
- Custo, latencia ou taxa de acerto de modelo.
- Foto, screenshot ou PDF.

## Checklist IA-First A Criar

Antes de novo release interno orientado ao produto, exigir:

- fixtures de contrato/parser IA passando em testes locais;
- validadores de schema passando;
- UI de receita adaptada usando resposta estruturada;
- endpoint local ou remoto configurado para teste;
- erro recuperavel para endpoint/JSON invalido;
- historico salvando snapshot estruturado;
- multiplicador local sem nova chamada IA.
