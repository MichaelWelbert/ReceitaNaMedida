# ADR-0015: Preservar texto original

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

O parser pode interpretar uma receita de forma parcial ou incorreta. Sem o texto original, o usuario perde referencia para revisar e o app perde fallback seguro.

## Decisao

O parser nunca descarta o texto original.

Cada item interpretado deve carregar `originalText`. Linhas nao entendidas continuam disponiveis como texto livre.

## Consequencias

- Revisao fica mais confiavel.
- Falhas parciais nao perdem informacao.
- O modelo de receita precisa separar texto original de campos estruturados.
