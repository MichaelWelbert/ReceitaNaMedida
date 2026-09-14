# ADR-0016: Receita com ingredientes e preparo misturados

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Receitas copiadas de sites, mensagens ou OCR podem misturar titulo, ingredientes, observacoes e modo de preparo. Exigir separacao perfeita antes de adaptar deixaria o fluxo pesado.

## Decisao

O parser estrutura como ingrediente apenas linhas/trechos com sinais suficientes. O restante e preservado como instrucao ou texto livre.

Itens reconhecidos podem ser adaptados mesmo quando outras partes permanecerem livres.

## Consequencias

- O app aproveita o que conseguiu interpretar.
- Falhas parciais nao bloqueiam o fluxo.
- O resultado final precisa preservar ingredientes adaptados e texto livre/instrucoes.
