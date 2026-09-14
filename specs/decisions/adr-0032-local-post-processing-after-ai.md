# ADR-0032: Ajustes Locais Depois da Resposta IA

Status: Approved

## Contexto

A ADR-0031 tornou a IA o motor principal de interpretacao e conversao culinaria. Mesmo assim, nem toda alteracao do usuario deve gerar nova chamada remota. Depois que a receita ja foi estruturada, alguns ajustes sao puramente matematicos ou de apresentacao.

## Decisao

Manter localmente apenas os ajustes posteriores a uma resposta estruturada e validada:

- multiplicador 0,5x, 1x, 1,5x e 2x;
- ajuste por rendimento conhecido;
- conversoes metricas simples, como g/kg e ml/L;
- arredondamento culinario de exibicao;
- preservacao de itens sem quantidade ou qualitativos;
- correcoes pontuais feitas pelo usuario em itens ja estruturados.

Esses ajustes partem dos valores estruturados originais recebidos da IA, nao do texto arredondado exibido na tela.

## Fora da Decisao

Nao manter como requisito central:

- parser local de ingredientes;
- banco amplo de densidades;
- catalogo local de equivalencias culinarias;
- curadoria de rotulos como condicao para converter receitas;
- inferencia local de ingredientes, grupos ou preparo.

## Consequencias

- A UI pode responder rapido a 0,5x, 1,5x e 2x.
- Historico precisa salvar snapshot estruturado e versao de schema.
- Testes locais devem focar validacao, escala e preservacao, nao cobertura de catalogo.
- Uma nova interpretacao do texto bruto continua dependendo do endpoint de IA.
