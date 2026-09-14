# Spec: Draft Recovery

Status: Approved

## Objetivo

Retomar ingredientes e ajustes apos interrupcao sem exigir conta.

## Comportamento e aceite

- Salvar automaticamente texto, correcoes por item, destino e ajuste de quantidade.
- Reabrir o app restaura o rascunho salvo e detalhes de unidade resolvidos, sem refazer perguntas sem motivo.
- Recalcular da entrada corrigida, nunca do resultado arredondado.
- Rascunho local e separado de historico e biblioteca de receitas.
- Falha de persistencia nao apaga estado atual em memoria nem invalida conversao.

## Dependencias

DraftRepository e persistencia local.

## Detalhamento tecnico

Definir estrategia de gravacao, consistencia, retencao e tratamento de dados corrompidos antes de implementar. Nao prometer recuperar alteracoes que nao chegaram a ser gravadas.

## Prioridade

P1.
