# Regras de Negocio

Status: rebaselined para arquitetura IA-first conforme ADR-0031.

## RN-001 IA Como Interpretador Principal

A interpretacao de ingredientes, unidades culinarias, grupos, alternativas, opcionais e preparo pertence ao pipeline de IA. O app nao precisa manter um banco local amplo de medidas para resolver o caso principal.

## RN-002 Endpoint Controlado

O app nunca chama o provedor de IA diretamente. Toda chamada passa por backend do projeto, que protege chave, prompt, rate limit, escolha de modelo e metricas.

## RN-003 Contrato Estruturado

A IA deve devolver JSON valido em um schema versionado. Em producao, nao aceitar markdown, explicacoes, raciocinio do modelo ou texto fora do contrato.

## RN-004 Validacao Obrigatoria

Toda resposta precisa passar por validacao de schema e sanidade:

- campos obrigatorios presentes;
- tipos corretos;
- quantidades finitas e nao negativas;
- ingrediente nao vazio quando o item for ingrediente;
- unidade suportada ou explicitamente preservada.

Resposta invalida vira erro recuperavel, nao UI parcialmente confiavel.

## RN-005 Incerteza

Incerteza culinaria nao gera uma etapa de revisao humana. Quando houver base suficiente, a IA retorna um valor aproximado marcado com `approximate=true`; quando nao houver base suficiente, preserva a medida original sem inventar quantidade, ingrediente ou conversao.

## RN-006 Preservacao

O texto original do item deve permanecer acessivel. O app preserva alternativas, opcionais, observacoes, qualificadores e grupos quando retornados pela IA.

## RN-007 Preparo

O modo de preparo nao deve ser melhorado ou reescrito. A unica alteracao permitida e sincronizar quantidades/unidades para evitar conflito com a lista convertida, quando a resposta da IA trouxer essa adaptacao com confianca.

## RN-008 Aproximacao

Conversoes culinarias aproximadas devem ser marcadas como aproximadas. O usuario ve o resultado util, nao formulas internas, densidades, tokens ou detalhes do modelo.

## RN-009 Conversao Rapida

Conversao rapida usa o mesmo pipeline conceitual da receita completa. Uma entrada como `1 1/2 xicara de farinha` e tratada como uma receita de um item.

## RN-010 Ajustes Locais Posteriores

Depois que a receita foi estruturada, ajustes matematicos simples sao locais e nao exigem nova chamada IA:

- multiplicadores 0,5x, 1x, 1,5x e 2x;
- ajuste por rendimento conhecido;
- g para kg, kg para g, ml para L e L para ml;
- temperatura quando ja estiver estruturada;
- forma, quando houver dados suficientes e a feature estiver ativa.

O fator sempre parte dos valores estruturados originais, nao de texto arredondado.

## RN-011 Dados Locais

Conversoes rapidas salvam apenas um resumo dos 5 itens mais recentes. Receitas adaptadas so entram em `Minhas receitas` quando o usuario confirma salvar. Dados locais preservam a resposta estruturada apresentada ao usuario, sua versao de schema, data, destino e indicador de aproximacao. Abrir uma receita salva nao recalcula com modelo ou prompt novo.

## RN-012 Rascunho

Rascunho local guarda entrada bruta, destino escolhido, resposta parcial opcional, correcoes locais e estado da tela. Falha de rede ou de IA nao apaga a entrada do usuario.

## RN-013 Foto e PDF

Foto, screenshot e PDF devem alimentar o mesmo pipeline do endpoint quando forem ativados. Nao criar parsers independentes para cada origem no app como caminho principal.

## RN-014 Legado Local

Parser local, catalogo, densidades e equivalencias ja implementados ficam como legado tecnico. Podem ser usados para fallback offline, testes ou comparacao de qualidade, mas nao definem mais as regras centrais do produto.
