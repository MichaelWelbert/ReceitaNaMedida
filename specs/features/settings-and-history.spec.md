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
- Cada sucesso de IA salva um snapshot textual local do resultado apresentado.
- Snapshot deve incluir entrada original, destino aplicado, schema, data, aproximacao e itens convertidos.
- Usuario pode abrir uma tela de historico a partir da Home.
- Tela de historico lista snapshots recentes em ordem decrescente.
- Tela de historico permite limpar todos os snapshots locais.

## Criterios de aceite

- Setup de cozinha aparece antes da Home quando ainda nao foi concluido.
- Ao concluir setup, app salva `kitchenSetupCompleted`.
- Ao reabrir o app com setup concluido, app abre direto no fluxo principal.
- Preferencias persistem ao reabrir o app.
- Alterar preferencias em Configuracoes muda o destino padrao dos proximos fluxos.
- Historico guarda conversoes recentes.
- Historico mostra entrada original, snapshot textual, schema e indicador de aproximacao.
- Historico e salvo automaticamente apenas em respostas validadas com sucesso.
- Historico pode ser limpo.
- Ao limpar historico, lista fica vazia sem afetar preferencias nem rascunho.
- Atualizacao de prompt, schema ou modelo nao recalcula nem altera resultados ja salvos no historico.
- Abrir resultado historico apenas para consulta preserva o snapshot registrado.
- Snapshot de historico nao depende de nova chamada IA.
- Historico curto mantem no maximo `ConversionHistoryRepository.DEFAULT_LIMIT` entradas recentes.
- Preferencias influenciam sugestoes futuras sem bloquear escolhas manuais.
- Medidas preferidas sao separadas do idioma da interface.

## Casos de falha

- Persistencia indisponivel.
- Dados locais corrompidos.
- Migration de preferencias falha.

## Dependencias

- `PreferencesRepository`.
- `ConversionHistoryRepository`.
- Persistencia local.
- `TargetPreset`.
- DataStore.
- Room.

## Prioridade

P2.
