# ADR-0006: Unidades comerciais

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Receitas frequentemente usam embalagens como lata, pacote, vidro, caixa, envelope e pote. Essas unidades ajudam o usuario a cozinhar, mas nem sempre possuem equivalencia confiavel em gramas ou ml.

## Decisao

Unidades comerciais devem ser tratadas como unidades proprias.

Elas podem ser escaladas por porcao ou forma, mas nao devem ser convertidas para gramas ou ml sem equivalencia cadastrada para aquele ingrediente/embalagem.

## Consequencias

- `1 lata de leite condensado` pode virar `2 latas` ao dobrar a receita.
- O app nao inventa que toda lata tem o mesmo peso ou volume.
- A biblioteca de ingredientes pode cadastrar equivalencias especificas no futuro.
