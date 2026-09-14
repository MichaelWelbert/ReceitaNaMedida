# Spec: Settings and History

Status: Draft

## Objetivo

Guardar preferencias basicas e facilitar repeticao de conversoes recentes.

## Comportamento esperado

- Na primeira experiencia, usuario passa por um setup de cozinha.
- Usuario escolhe perfil/preferencias principais de medidas.
- Usuario escolhe temperatura preferida.
- Usuario escolhe idioma.
- Usuario pode escolher medidas preferidas, independentemente do idioma.
- App usa as preferencias como destino padrao em conversao rapida e adaptacao de receita.
- Conversao rapida ainda permite override local de unidade sem alterar as preferencias globais.
- App salva historico local curto de conversoes rapidas e receitas adaptadas.

## Criterios de aceite

- Setup de cozinha aparece antes da Home quando ainda nao foi concluido.
- Ao concluir setup, app salva `kitchenSetupCompleted`.
- Ao reabrir o app com setup concluido, app abre direto no fluxo principal.
- Preferencias persistem ao reabrir o app.
- Alterar preferencias em Configuracoes muda o destino padrao dos proximos fluxos.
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
- `TargetPreset`.
- DataStore.

## Prioridade

P2.
