# ADR-0011: Arredondamento culinario

Status: Approved

Nota pos-ADR-0031: continua vigente apenas para exibicao e ajustes locais depois que a receita ja foi estruturada pela IA. Nao implica motor local de densidades ou catalogo amplo.

## Contexto

Resultados matematicamente exatos podem ser ruins para cozinha, como `83,333333 g` ou `2,666 colheres`. O app precisa mostrar valores usaveis sem perder precisao interna.

## Decisao

O calculo interno mantem precisao. A exibicao usa arredondamento culinario:

- gramas e ml abaixo de 10: ate 1 casa decimal;
- gramas e ml a partir de 10: inteiro;
- temperatura: inteiro;
- colheres: preferir fracoes comuns;
- itens de contagem: preferir inteiros ou fracoes culinarias simples.

## Consequencias

- O usuario ve medidas mais naturais.
- Recalculos futuros nao acumulam erro de arredondamento.
- A camada de apresentacao precisa separar valor interno e texto exibido.
