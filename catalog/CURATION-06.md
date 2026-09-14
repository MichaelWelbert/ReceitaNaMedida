# Rodada 06: rotulos brasileiros para farinha e polvilhos

Data: 2026-09-13. Sete referencias de rotulos foram adicionadas ao catalogo de pesquisa. Nenhuma foi liberada para producao.

## Fontes verificadas

### Farinha de trigo comum no Brasil

Tres fabricantes brasileiros declaram a mesma medida caseira para farinha de trigo comum:

| Fonte | Produto | Medida declarada |
| --- | --- | --- |
| [Dona Benta](https://www.cozinhadonabenta.com.br/produtos/dona-benta/farinha-de-trigo-dona-benta-tipo-1-1kg-saco/) | Farinha de Trigo Tradicional Tipo 1 | 50 g = 1/2 xicara de cha |
| [Marata](https://marata.com.br/produto/farinha-de-trigo-marata-tipo-1-sem-fermento/) | Farinha de Trigo Tradicional Tipo 1 | 50 g = 1/2 xicara de cha |
| [Vilma](https://www.vilma.com.br/produto/farinha-de-trigo-tradicional-1kg-2/) | Farinha de Trigo Tradicional | 50 g = 1/2 xicara |

Isso cria evidencia de mercado para farinha de trigo brasileira comum, diferente de `all-purpose flour` norte-americana. Ainda assim, a medida vem de rotulo nutricional; pode ser arredondada e nao documenta metodo de colherar, compactar ou nivelar.

### Polvilho doce e azedo

Foram adicionados quatro rotulos:

| Fonte | Produto | Medida declarada |
| --- | --- | --- |
| [Yoki Polvilho Doce](https://www.yoki.com.br/produtos/polvilho-doce-500-g) | Polvilho doce | 20 g = 1 colher de sopa |
| [Rocha Polvilho Doce](https://rochaalimentos.com.br/produtos/polvilho-doce/) | Polvilho doce | 20 g = 1 colher de sopa |
| [Yoki Polvilho Azedo](https://www.yoki.com.br/produtos/polvilho-azedo-500-g) | Polvilho azedo | 20 g = 1 colher de sopa |
| [Rocha Polvilho Azedo](https://rochaalimentos.com.br/produtos/polvilho-azedo/) | Polvilho azedo | 20 g = 1 colher de sopa |

Tambem apareceram evidencias conflitantes em varejo/granel indicando 20 g como 2 colheres de sopa. Por isso, os 20 g por colher entram como evidencia de rotulo, nao como conversao culinaria pronta.

## Decisoes

1. Criar o perfil `brand_label_declared_household` para porcoes de rotulo que declaram medida caseira. Esse perfil nao tem capacidade em ml e nao equivale ao perfil padrao do app.
2. Registrar farinha de trigo brasileira comum separadamente de `all-purpose flour`.
3. Registrar polvilho doce e polvilho azedo separadamente, mesmo quando os rotulos declaram a mesma porcao.
4. Nao promover esses registros a candidatos primarios de producao ate validar se a medida e colher rasa, cheia ou apenas porcao nutricional arredondada.
5. Nao usar TBCA em seed comercial enquanto a restricao de reutilizacao continuar aberta, embora seus achados possam orientar perguntas de curadoria.

## Impacto no MVP

Para receitas brasileiras digitadas pelo usuario, o motor futuro deve ter um caminho provavel para farinha de trigo comum e polvilhos, mas ainda precisa de uma decisao editorial/teste antes de usar essas medidas sem ressalva.

Estado atual:

- farinha de trigo comum: evidencia convergente de 100 g por xicara declarada em rotulos brasileiros;
- polvilho doce: evidencia convergente de 20 g por colher de sopa em rotulos, mas metodo de enchimento pendente;
- polvilho azedo: evidencia convergente de 20 g por colher de sopa em rotulos, com conflito externo a resolver;
- todos: `productionReady=false`.
