# Rodada 03: fonte reutilizavel e cobertura hispanica

Data: 2026-09-13. Decisoes de curadoria sujeitas a revisao do usuario.

## Fonte prioritaria

Priorizar a pesquisa no [USDA FoodData Central](https://fdc.nal.usda.gov/), que declara seus dados em dominio publico sob CC0. Registrar atribuicao mesmo assim. Isso resolve a disponibilidade de reutilizacao dos dados dessa fonte, nao sua adequacao culinaria ou equivalencia entre mercados.

Usar os [downloads oficiais](https://fdc.nal.usda.gov/download-datasets/) na curadoria. Nao introduzir API, chave, servidor ou consulta em tempo de uso no aplicativo. Nenhum arquivo foi baixado ou valor importado nesta rodada.

Para cada candidato, registrar FDC ID, tipo de dado, versao do conjunto, descricao original, estado, medida original e peso correspondente. Separar porcoes com peso de valores nutricionais por 100 g: estes ultimos nao fornecem densidade. Manter produtos de marca restritos ao produto, sem promover automaticamente suas porcoes para todo ingrediente.

Liberar uma equivalencia somente depois de conferir identidade, estado, utensilio, preenchimento, fonte e adequacao ao mercado. Se faltar capacidade do utensilio, preservar a equivalencia direta e nao derivar g/ml.

## Espanhol: reconhecimento nao e equivalencia

A [GOYA identifica Masarepa como farinha de milho precocida](https://www.goya.com/en/masarepa/). A [MASECA descreve sua origem na farinha de milho nixtamalizado](https://www.maseca.com.mx/con%C3%B3cenos/). Essas evidencias reforcam manter precooked_corn_flour e masa_harina separados. Nao habilitar marca inteira como alias de um unico produto.

Uma entrada generica como harina de maiz nao deve selecionar silenciosamente entre essas identidades. Quando ja estiver em g, converter e multiplicar sem resolver a identidade. Quando a identidade afetar uma conversao volumetrica, usar contexto confiavel ou pedir somente a distincao necessaria.

Nao atribuir perfil de xicara automaticamente porque a interface esta em espanhol. Idioma, mercado e utensilio sao informacoes separadas. Estes criterios tambem se aplicam a portugues e ingles.

## Criterios de aceitacao

- 500 g de harina de maiz, 2x: 1 kg, sem perguntar qual farinha.
- 2 paquetes de harina de maiz, 2x: 4 paquetes, sem presumir peso.
- 1 taza de harina de maiz, destino g: nao escolher entre farinhas de milho sem evidencia relevante; resolver apenas essa linha.
- 250 ml de leche, destino ml, 2x: 500 ml, sem exigir teor de gordura.
- 1 cucharada de ingrediente desconhecido, destino ml: usar perfil de utensilio resolvido, sem exigir densidade.
- 1 cucharada de ingrediente desconhecido, destino g: nao assumir densidade da agua; aplicar a politica de referencia justificada ou preservar o original.

Sao especificacoes, nao testes executados de um motor. O catalogo permanece com 143 identidades candidatas e 16 referencias numericas em pesquisa. Esta rodada nao aumenta a cobertura numerica validada.

## Ordem de trabalho

1. Selecionar e inspecionar um conjunto oficial USDA com porcoes domesticas.
2. Curar primeiro farinhas, acucares, amidos, sal e gorduras presentes nos fluxos principais.
3. Conferir diferencas de produto por mercado; buscar complemento regional quando USDA nao representar o ingrediente.
4. Associar equivalencias aprovadas ao corpus pt/en/es e medir linhas convertidas, preservadas e que exigem pergunta separadamente.
