# ADR-0009: Adaptacao de forma por area

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Adaptar receita para outra forma e util, mas calcular volume completo exigiria altura/profundidade, tipo de massa e comportamento no forno. Isso aumentaria a complexidade do MVP.

## Decisao

No MVP, adaptacao de forma usa area como aproximacao oficial:

- forma redonda: `PI * raio * raio`;
- forma retangular/quadrada: `largura * comprimento`.

Altura/profundidade fica fora do MVP.

## Consequencias

- O fluxo permanece simples.
- A aproximacao cobre os casos mais comuns de troca de forma.
- Receitas muito sensiveis a altura da massa podem exigir ajuste manual futuro.
