# ADR-0022: Ingredientes repetidos e secoes da receita

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Um mesmo ingrediente pode aparecer em diferentes partes da receita, como acucar na massa e na cobertura. Somar essas ocorrencias perde a distribuicao necessaria ao preparo.

## Decisao

Manter cada ocorrencia separada, preservando sua secao quando identificavel e a ordem original. Sem secao identificavel, manter a ordem sem inventar agrupamentos.

Adaptar cada ocorrencia escalavel individualmente, conforme as regras existentes.

## Consequencias

- Ocorrencias podem compartilhar o ingrediente da biblioteca sem compartilhar a identidade do item da receita.
- O modelo deve preservar ordem e associacao opcional a uma secao.
- Nao somar nem remover automaticamente ingredientes repetidos.
- Dobrar `100 g de acucar` na massa e `50 g de acucar` na cobertura produz `200 g` e `100 g` em seus respectivos lugares.
