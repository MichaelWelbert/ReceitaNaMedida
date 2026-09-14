# Catalogo Inicial: Proposta de Cobertura

Status: Superseded para o MVP IA-first.

Este documento permanece como historico de curadoria e possivel fallback tecnico. Ele nao orienta mais o fluxo principal do produto apos a ADR-0031. O MVP vigente nao depende de banco local amplo de ingredientes, aliases, densidades ou equivalencias para interpretar receitas; essa responsabilidade migrou para o endpoint de IA e seu schema validado.

Status anterior: Draft. Lista candidata para discussao, nao seed pronto para producao.

## Lote de curadoria criado

catalog/INVENTORY.md, catalog/MVP-INGREDIENTS.md e catalog/research/catalog.v0.1.json materializam esta proposta: 143 identidades candidatas, 429 nomes pt/en/es, 29 aliases regionais candidatos, 32 referencias numericas conferidas nas fontes e politica de selecao para MVP. Nenhum registro esta liberado como seed final de producao.
Decisoes editoriais da rodada e lacunas estao em catalog/README.md. Verificacao estrutural: node catalog/validate.mjs; nao substitui revisao linguistica ou culinaria.

Atualizacao de fontes: [rodada 09](../catalog/CURATION-09.md) decide equivalencias diretas do MVP. [Rodada 08](../catalog/CURATION-08.md) decide aproximacoes de rotulo para MVP. [Rodada 07](../catalog/CURATION-07.md) fecha a politica de enchimento de medida e uso de rotulos. [Rodada 06](../catalog/CURATION-06.md) adiciona rotulos brasileiros para farinha de trigo comum, polvilho doce e polvilho azedo. [Rodada 05](../catalog/CURATION-05.md) define o candidato de perfil padrao do MVP para utensilios genericos e seleciona candidatos primarios de pesquisa. [Rodada 04](../catalog/CURATION-04.md) incorpora nove porcoes USDA em pesquisa, sucedendo os criterios da rodada 03. Sem dependencia online no app e sem liberacao automatica para producao.

## Objetivo

Reconhecer ingredientes com poucas perguntas e converter medidas com referencias rastreaveis. Cobertura de nomes e cobertura de conversoes sao coisas diferentes.
Nenhum ingrediente abaixo recebe densidade por estar nesta lista. Destinos novos sao propostas; os destinos ja aprovados permanecem.

## Cobertura internacional desde a base

Requisito confirmado: catalogo amplo para mercados de lingua portuguesa, inglesa e espanhola, preparado para alemao, russo e outros idiomas. Nao limitar a ingredientes brasileiros traduzidos.
As receitas fornecidas sao testes iniciais, nao limite de cobertura nem evidencia suficiente para concluir o catalogo.
Mapear ingredientes, nomes regionais e medidas por mercado; idioma da interface nao identifica sozinho o pais ou perfil da receita.

## Testes iniciais: exemplos do usuario

| Ingrediente | Destino no modo misto | Dado necessario |
| --- | --- | --- |
| Farinha de trigo | g | Equivalencia de volume/massa quando entrada nao for peso |
| Polvilho doce | g | Fonte especifica; nao confundir com polvilho azedo ou goma hidratada |
| Leite integral | ml | Capacidade da medida; densidade apenas se destino explicito for g |
| Agua | ml | Capacidade da medida |
| Oleo | ml | Capacidade da medida; tipo importa se precisar de densidade |
| Acucar branco | g | Referencia compativel com tipo e enchimento da medida |
| Sal fino | g | Referencia especifica; nao usar sal grosso como equivalente |
| Fermento biologico seco | g | Distinguir de quimico e fresco |
| Parmesao ralado | g se medido em volume/peso | Preservar pacote; equivalencia depende do estado ralado |
| Queijo meia cura e mussarela | g se medido em volume/peso | Aproveitar peso explicito; nao exigir escolher queijo quando ja houver peso |
| Ovos | unidade | Preservar contagem, sem equivalencia de peso obrigatoria |

Objetivo de aceite: executar as duas listas fornecidas pelo usuario, incluindo pesos ja informados, liquidos, pacotes e multiplicacao, com premissas de medidas explicitas.

## Cobertura candidata por familia

As familias organizam os dados internamente; nao viram um questionario ou arvore obrigatoria para o usuario.

| Familia | Ingredientes candidatos | Destino proposto |
| --- | --- | --- |
| Farinhas e amidos | Trigo comum, trigo integral, farinha de arroz, farinha de aveia, farinha de amendoas, farinha de coco, amido de milho, polvilho doce, polvilho azedo, fecula de batata, fuba, farinha de mandioca, farinha de rosca, goma de tapioca hidratada | g |
| Acucares e doces | Acucar refinado, cristal, mascavo, demerara, confeiteiro, mel, melado | g |
| Fermentos e pos | Fermento quimico, biologico seco, biologico fresco, bicarbonato, cacau em po, chocolate em po, achocolatado, leite em po, gelatina em po | g |
| Liquidos | Agua, leite integral, semidesnatado, desnatado, leite de coco, oleos de soja/girassol/canola, azeite, vinagre, suco de limao, suco de laranja, extrato de baunilha | ml |
| Gorduras e laticinios | Manteiga com/sem sal, margarina, banha, iogurte natural, creme de leite, leite condensado, requeijao, cream cheese | g |
| Queijos | Parmesao, mussarela, meia cura, ricota | g quando medidos; preservar embalagem/contagem |
| Graos e complementos | Arroz cru, feijao cru, lentilha seca, aveia em flocos, coco ralado, amendoim, nozes, castanha de caju, uvas-passas, gotas de chocolate | g quando medidos; preservar unidades |
| Temperos | Sal fino, sal grosso, canela em po, pimenta-do-reino moida, paprica, cominho em po, oregano seco | g quando quantitativos e com equivalencia; preservar a gosto/pitada |

Ovos, frutas e vegetais inteiros podem ser reconhecidos e multiplicados sem densidade. Banana amassada e banana inteira nao compartilham automaticamente a mesma regra de medida.
Frutas/vegetais picados, pures e ingredientes de outros mercados integram o levantamento inicial; equivalencias dependem de corpus de receitas e fontes.
Esta e uma base de cobertura proposta, nao uma alegacao de catalogo completo ou ranking estatistico de uso.

## Ampliacao candidata por mercado

Termos abaixo sao candidatos de pesquisa, nao aliases equivalentes nem valores de densidade aprovados. Ha sobreposicao entre mercados; a organizacao nao restringe ingredientes a um pais.

| Mercado a cobrir | Candidatos adicionais de pesquisa |
| --- | --- |
| Brasil e Portugal | Farinha de milho, sêmola, natas, queijo fresco, grao-de-bico, tremoco, frutos secos, farinha de alfarroba |
| EUA e Canada | All-purpose flour, bread flour, cake flour, self-rising flour, cornmeal, buttermilk, heavy cream, sour cream, shortening, maple syrup, corn syrup, pumpkin puree, peanut butter |
| Reino Unido, Irlanda, Australia e Nova Zelandia | Plain flour, self-raising flour, caster sugar, icing sugar, golden syrup, treacle, double cream, single cream, suet, custard powder, desiccated coconut |
| Espanha | Harina de fuerza, harina de reposteria, nata para montar, nata para cocinar, cuajada, almendra molida, pan rallado, azafran |
| Mexico e America Central | Masa harina, harina de maiz nixtamalizado, piloncillo, crema, frijoles, chiles secos, pepitas, manteca |
| America do Sul de lingua espanhola | Harina leudante, harina de maiz precocida, panela, chancaca, dulce de leche, manjar, crema de leche, queso fresco, quinoa |
| Transversais | Bebidas de soja/aveia/amendoa, tofu, tahine, gergelim, arroz integral, couscous, bulgur, cogumelos secos, frutas secas, pure de tomate, tomate concentrado, molhos e pastas |
| Etapas futuras de alemao e russo | Levantar vocabulario, ingredientes e medidas locais ao ativar esses idiomas; nao assumir que traducao do catalogo atual resolve a cobertura |

Incluir formas de preparo relevantes nas fichas, sem expor listas extensas de variacoes ao usuario.

## Identidade e nomes regionais

Status desta organizacao: Approved. Nomes e equivalencias individuais continuam sujeitos a validacao.

Um ingrediente tem identidade independente de idioma. Alias validado pode apontar para essa identidade; produto semelhante nao recebe a mesma equivalencia automaticamente.
Cada alias pode carregar idioma e mercado, enquanto perfil de medidas fica separado. O app resolve nomes seguros automaticamente e so pergunta quando ambiguidade restante muda a conversao. Nao exigir selecao de pais a cada conversao.
Nao traduzir ou substituir o nome original na lista sem necessidade. Mostrar identificacao resolvida como apoio quando ajudar a corrigir.
Exemplo de comportamento: water e agua podem apontar para agua; termos genericos de creme ou farinha precisam de correspondencia especifica antes de compartilhar equivalencias.

## Marcas como aliases

Status: Approved. Reconhecer marca como alias apenas quando identificar um produto especifico com seguranca. Marca isolada nao determina ingrediente, densidade nem peso da embalagem.
Associacoes validadas sao aplicadas automaticamente; pedir detalhe apenas quando ambiguidade restante afetar a conversao. Produtos distintos de uma mesma marca nao compartilham equivalencias por esse motivo.

## Variacoes sem sobrecarregar o usuario

Status: Approved para um ingrediente principal com equivalencias por estado.

- Manter identidade principal e associar equivalencias aos estados relevantes, como inteiro/ralado/picado. Produtos diferentes continuam com identidades distintas.
- Extrair o estado do texto automaticamente, sem confirmar informacao explicita.
- Em g para g/kg, estado ausente nao exige pergunta. Em volume para massa, usar referencia do estado aplicavel; perguntar apenas se ausencia impedir uma conversao confiavel.
- Preservar morno e outras observacoes sem criar pergunta se nao afetarem a operacao.
- Usar informacao explicita do texto; nao mostrar todas as variacoes antes de calcular.
- Nome generico pode apontar a uma familia; so pedir detalhe se resultado depender de resolver a ambiguidade.
- Embalagem e unidade de medida, nao ingrediente nem marca.
- Estado do ingrediente pertence a equivalencia, evitando uma unica densidade global inadequada.

## Medidas: inventario a validar

| Tipo | Cobertura proposta | Regra |
| --- | --- | --- |
| Massa metrica | g, kg, mg | Conversao direta; mg auxilia pequenas quantidades |
| Volume metrico | ml, l | Conversao direta |
| Utensilios | Xicara, colher de sopa, colher de cha, colher de sobremesa, copo | Capacidade por perfil ou escolha explicita, nao valor universal |
| Internacionais | oz de massa, lb, fl oz, cup, tbsp, tsp | Distinguir massa/volume e perfil regional antes de validar fatores |
| Contagem/embalagens | Ovo, unidade, pacote, lata, pote, caixa, envelope | Preservar unidade e escalar quantidade |
| Qualitativos | A gosto, fio, pitada | Regras aprovadas; nao atribuir densidade ficticia |
| Temperatura | Celsius, Fahrenheit | Conversao direta fora da lista de ingredientes |

Xicara 240 ml e colher de sopa 15 ml continuam premissas dos exemplos. Esta proposta nao as declara medidas universais.
Perfil regional e independente de idioma. Cup/taza/xicara nao sao equivalentes so por traducao.
Decisao de curadoria atual: `culinary_240_15_5` e candidato a perfil padrao do MVP para medidas genericas digitadas pelo usuario, com resultado aproximado. Ele nao substitui o perfil indefinido preservado em fontes externas, nem autoriza derivar densidade de referencias em cup/tbsp/tsp.
Referencia de rotulo que declara medida caseira usa perfil proprio e enchimento `not_reported`; nao resolve automaticamente `rasa`, `cheia`, `bem cheia` ou `compactada`.
Decisao MVP: farinha de trigo comum brasileira pode usar `1/2 xicara ~= 50 g` como aproximacao sem qualificador; polvilho doce/azedo em colher nao converte automaticamente por rotulo. Mel, acucar branco granulado, sal fino/table salt e all-purpose flour possuem equivalencias diretas aprovadas no escopo definido em catalog/MVP-INGREDIENTS.md.

## Aliases e idiomas

IDs internos estaveis em ingles; nomes visiveis e aliases em pt/en/es. O nome original digitado e preservado.
Aliases candidatos precisam de validacao linguistica e culinaria:

| Conceito | PT | EN | ES |
| --- | --- | --- | --- |
| Agua | agua | water | agua |
| Leite integral | leite integral | whole milk | leche entera |
| Amido de milho | amido de milho | cornstarch | almidon de maiz |
| Fermento quimico | fermento quimico | baking powder | polvo de hornear |

Termos como corn flour, cream, nata, levadura e farinha nao recebem mapeamento unico sem considerar mercado e contexto. Nao tratar fermento quimico e biologico como sinonimos.

## Registro de equivalencia

Proposta de contrato documental:

- ingredientId e estado/preparo aplicavel;
- medida original e quantidade conforme fonte;
- massa ou volume equivalente e unidade;
- capacidade/perfil da medida quando documentados;
- enchimento: nivelado, cheio, compactado ou nao informado;
- fonte, localizador do registro e data de consulta;
- metodo: equivalencia direta ou densidade derivada;
- limitacoes, status de validacao e versao.

Manter equivalencias separadas dos nomes do ingrediente. Densidade em g/ml so pode ser derivada se massa E volume em ml estiverem estabelecidos. Um valor em cup nao autoriza assumir 240 ml para aquela fonte.
Referencias conflitantes devem ser avaliadas por estado/metodo/perfil; nao tirar media automaticamente.

Politica aprovada: escolher na curadoria a referencia correspondente ao ingrediente, estado e medida utilizados, mantendo uma fonte principal por combinacao. O app aplica essa escolha sem pedir ao usuario que selecione uma tabela. Fontes alternativas permanecem rastreaveis para revisao; sua existencia nao autoriza media automatica.

Equivalencias aprovadas para o MVP: mel, acucar branco granulado, sal fino/table salt e all-purpose flour quando o contexto do texto realmente resolver essa identidade. Acucar em tablespoon tem derivacao controlada e aproximada. Selecoes adiadas: amido de milho por divergencia entre fontes; manteiga por metodo/reutilizacao; polvilhos em colher por falta de metodo de enchimento.

## Fontes identificadas

Consulta inicial em 2026-09-13. Disponibilidade publica nao significa licenca de redistribuicao aprovada.

1. [TBCA, USP/FoRC](https://tbca.net.br/): fichas de acucar/sal e metodologia examinadas; distribuicao bloqueada ate esclarecer autorizacao ou adotar alternativa, devido as condicoes publicadas. Perfis de utensilio diferem dos exemplos do app. Ver [rodada 02](../catalog/CURATION-02.md); nenhuma equivalencia TBCA importada.
2. [FAO/INFOODS Density Database v2](https://www.fao.org/food-composition/tables-and-databases/detail/(global--2012)-fao-infoods-density-database---version-2/en): referencia especifica de densidades. Compatibilidade de cada registro com ingredientes/estados ainda precisa de avaliacao; nao importada.
3. [King Arthur Baking, Ingredient Weight Chart](https://www.kingarthurbaking.com/learn/ingredient-weight-chart): equivalencias culinarias para panificacao. Preservar medida e preparo publicados; nao converter cup para ml sem validar convencao.
4. [NIST, Metric Household](https://www.nist.gov/pml/owm/metric-household): capacidades arredondadas de referencia, nao um perfil universal. Separado das premissas culinarias 240/15/5 dos exemplos.
5. [USDA FoodData Central](https://fdc.nal.usda.gov/download-datasets/): SR Legacy 04/2018 usado como fonte historica oficial para primeiras porcoes CC0.

Leituras pontuais verificadas na tabela King Arthur: farinha all-purpose 120 g por cup; fermento quimico 4 g por teaspoon. Sao observacoes da fonte, nao equivalencias liberadas para o catalogo do app.

## Distribuicao e atualizacao

Status: Approved para o MVP. Catalogo incluido no app, disponivel offline sem download inicial separado. Novos ingredientes, aliases e equivalencias chegam nas atualizacoes do aplicativo pela Play Store, com versao identificada do catalogo.
Nao criar servidor ou sincronizacao remota para distribuir o catalogo nesta etapa. A instalacao existente continua usando os dados locais ate receber uma atualizacao do app.

Historico: regra aprovada. Preservar resultados ja salvos quando uma equivalencia for corrigida em atualizacao. Novas conversoes usam o catalogo novo; consultar historico nao recalcula nem modifica valores silenciosamente.

## Estados de validacao propostos

- Candidate: ingrediente/alias proposto.
- SourceLocated: fonte encontrada; falta validar registro.
- VerifiedReference: valor e contexto conferidos na fonte.
- ReadyForSeed: identidade, perfil, uso, direitos de reutilizacao e testes revisados.
- UnsupportedConversion: nome reconhecido, sem equivalencia suficiente para aquela operacao.

Os estados sao internos. O usuario ve resultado ou uma duvida concreta, nao o processo de curadoria.

## Ordem de trabalho

1. Validar identidade, aliases regionais e cobertura internacional proposta.
2. Reunir corpus de receitas por mercado, incluindo os exemplos do usuario.
3. Resolver medidas/perfis e fontes por ingrediente e estado.
4. Curar equivalencias e aliases pt/en/es com rastreabilidade.
5. Gerar seed apenas com registros prontos e medir cobertura separadamente por mercado.

## Criterio para considerar a base pronta

Listas do usuario cobertas; referencias rastreaveis; nenhuma densidade inventada; cup/perfil nao confundidos; aliases ambiguos testados; destinos automaticos definidos e conversoes nao suportadas preservadas.
Tambem exigir avaliacao em corpus internacional: portugues, ingles e espanhol, com diversidade de mercados. Meta numerica e tamanho do corpus ainda a definir; nao declarar completo com base apenas nas duas receitas iniciais.
Cobertura significa percentual de itens convertidos/preservados corretamente sem pergunta, nao apenas numero bruto de ingredientes.
