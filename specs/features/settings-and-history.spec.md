# Spec: Settings and History

Status: Draft

## Objetivo

Guardar preferencias basicas e facilitar repeticao de conversoes recentes.

## Comportamento esperado

- Usuario escolhe sistema preferido de unidades.
- Usuario escolhe temperatura preferida.
- Usuario escolhe idioma.
- Usuario pode escolher medidas preferidas, independentemente do idioma.
- App salva historico local curto de conversoes rapidas e receitas adaptadas.

## Criterios de aceite

- Preferencias persistem ao reabrir o app.
- Historico guarda conversoes recentes.
- Historico pode ser limpo.
- Atualizacao de prompt, schema ou modelo nao recalcula nem altera resultados ja salvos no historico.
- Abrir resultado historico apenas para consulta preserva o snapshot registrado.
- Preferencias influenciam sugestoes futuras sem bloquear escolhas manuais.
- Medidas preferidas sao separadas do idioma da interface.

## Casos de falha

- Persistencia indisponivel.
- Dados locais corrompidos.
- Migration de preferencias falha.

## Dependencias

- `PreferencesRepository`.
- Persistencia local.

## Prioridade

P2.
