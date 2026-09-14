# Checklist de Release Interno

Status: checklist operacional do MVP Android local.

## Build

- `node catalog/validate.mjs`
- `./gradlew testDebugUnitTest`
- `./gradlew assembleDebug`

APK debug:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Fluxo manual principal

Entrada:

```text
1 kg de farinha de trigo aproximadamente
1 e 1/2 xicara de leite morno
1/2 xicara de agua morna
1/2 xicara de oleo
4 colheres (sopa) de acucar
1 colher (sopa) de sal
2 ovos
10 g de fermento biologico seco
```

Resultado esperado em `1x`:

```text
1 kg de farinha de trigo aproximadamente
360 ml de leite morno
120 ml de agua morna
120 ml de oleo
aprox. 50 g de acucar
18 g de sal
2 ovos
10 g de fermento biologico seco
```

Resultado esperado em `2x`:

```text
2 kg de farinha de trigo aproximadamente
720 ml de leite morno
240 ml de agua morna
240 ml de oleo
aprox. 101 g de acucar
36 g de sal
4 ovos
20 g de fermento biologico seco
```

## Acessibilidade basica

- Campos de texto possuem labels.
- Navegacao principal usa labels visiveis.
- Resultado parcial exibe estado por item.
- Itens preservados aparecem como `mantido`, nao como erro fatal.
- Areas de toque usam componentes Material.

## Limitacoes conhecidas

- UI visual ainda e MVP funcional, sem layout final do plano conceitual v3.
- Historico possui repository e tela, mas salvar conversoes no historico ainda sera conectado ao fluxo final.
- Correcoes contextuais existem no dominio/ViewModel, mas a UI ainda nao tem tela dedicada de edicao por item.
- Preferencias persistem no repository, mas a tela de ajustes ainda mostra valores padrao.
- Parser cobre os casos P0 principais; sinonimos amplos e erros de digitacao ainda serao refinados.
- Nao ha OCR, imagem, PDF, backend, login, sync, ads ou billing.
