# Spec: Settings and History

Status: Draft

## Objetivo

Guardar preferencias basicas e facilitar repeticao de conversoes recentes.

## Comportamento esperado

- Usuario escolhe sistema preferido de unidades.
- Usuario escolhe temperatura preferida.
- Usuario escolhe idioma.
- Usuario pode ter perfil de medidas preferido para definir capacidades de unidades regionais, independentemente do idioma.
- App salva historico local curto de conversoes rapidas.

## Criterios de aceite

- Preferencias persistem ao reabrir o app.
- Historico guarda conversoes recentes.
- Historico pode ser limpo.
- Atualizacao do catalogo nao recalcula nem altera resultados ja salvos no historico.
- Novas conversoes usam a versao atual do catalogo; abrir resultado historico apenas para consulta preserva o resultado registrado.
- Preferencias influenciam sugestoes futuras sem bloquear escolhas manuais.
- Perfil de medidas e separado do idioma da interface.

## Casos de falha

- Persistencia indisponivel.
- Dados locais corrompidos.
- Migration de preferencias falha.

## Dependencias

- `PreferencesRepository`.
- Persistencia local.

## Prioridade

P2.
