# ADR-0014: Ingredientes ambiguos

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Alguns termos podem representar ingredientes diferentes. Escolher automaticamente pode gerar conversoes muito erradas.

Exemplos:

- coco pode ser coco ralado, leite de coco ou oleo de coco;
- cream pode ser creme de leite, heavy cream ou cream cheese;
- flour pode ser farinha de trigo, farinha de amendoas ou farinha de arroz;
- chocolate pode ser chocolate em po, cacau ou barra de chocolate.

## Decisao

Quando o termo for ambiguo, o app nao escolhe sozinho. Ele mostra poucas opcoes provaveis para confirmacao.

## Consequencias

- Reduz risco de conversao errada.
- Historico: no fluxo IA-first vigente, ambiguidade culinaria normal deve virar aproximacao ou preservacao, nao uma revisao obrigatoria.
- A biblioteca precisa saber agrupar aliases ambiguos e candidatos provaveis.
