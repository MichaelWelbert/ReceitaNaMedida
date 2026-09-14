# Catalogo em Curadoria

O usuario autorizou avancar na organizacao e listar decisoes para revisao posterior.

- INVENTORY.md: lista legivel de 143 identidades candidatas e nomes pt/en/es.
- MVP-INGREDIENTS.md: contrato de ingredientes para o MVP, com conversoes aprovadas, aproximacoes, preservacoes e adiamentos.
- research/catalog.v0.1.json: dados estruturados, 29 aliases regionais candidatos, ambiguidades, 32 referencias numericas conferidas e politica inicial de selecao primaria.
- validate.mjs: verificacao estrutural sem dependencias; executar node catalog/validate.mjs.

Esta pasta e material de especificacao/curadoria. Nao e seed pronto, parser ou implementacao Android.
Todos os nomes propostos requerem revisao; nenhuma das 32 referencias esta liberada para producao. Valor conferido na fonte nao significa identidade, perfil, metodo e reutilizacao integralmente validados.

## Decisoes desta rodada

1. Separar identidade, nomes/aliases, estados e referencias. Uma traducao nao autoriza compartilhar equivalencia.
2. Incluir ingredientes internacionais desde o primeiro inventario, nao apenas traducao da lista brasileira.
3. Deixar marcas fora do primeiro lote ate validar produto especifico.
4. Preservar todo item contado ou embalado, mesmo quando seu destino preferido para medidas seja g.
5. Manter farinha de trigo generica separada de farinha all-purpose, bread e cake ate validar identidade por mercado.
6. Nao habilitar aliases regionais candidatos automaticamente antes de revisao. Essa restricao e da curadoria, nao uma pergunta ao usuario em cada conversao.
7. Guardar referencia publicada sem derivar g/ml de cup quando a capacidade da fonte estiver indefinida.
8. Separar perfil de exemplo 240/15/5 do perfil arredondado NIST 237/15/4,9. Nenhum e atribuido automaticamente pelo idioma.
9. Usar destino g para pastas/xaropes e oleo de coco como proposta editorial, preservando estado e permitindo revisao.
10. Nao somar ou tirar media de fontes conflitantes. Referencias coletadas ainda precisam de selecao principal antes de producao.
11. Usar `culinary_240_15_5` como candidato a perfil padrao do MVP para medidas genericas digitadas pelo usuario, sem tratar isso como perfil universal ou fonte externa.
12. Promover apenas candidatos primarios de pesquisa quando identidade, unidade e contexto forem compatíveis; amido de milho continua pendente por divergencia.
13. Tratar porcoes de rotulos brasileiros como evidencia de mercado, nao como medida culinaria precisa ate validar metodo de enchimento.
14. Separar enchimento digitado (`rasa`, `cheia`, `bem cheia`, `compactada`, ausente) de enchimento conhecido na fonte; referencia `not_reported` nao resolve qualificadores explicitos.
15. Aprovar para MVP apenas a aproximacao de farinha de trigo comum brasileira em xicara; rejeitar conversao automatica de polvilho doce/azedo por colher baseada somente em rotulo.
16. Aprovar equivalencias diretas de MVP para mel, acucar branco granulado, sal fino/table salt e all-purpose flour; aprovar derivacao controlada de tablespoon para acucar.

## Referencias

[King Arthur](https://www.kingarthurbaking.com/learn/ingredient-weight-chart) forneceu 10 equivalencias pontuais, com medida original preservada.
[FAO/INFOODS](https://www.fao.org/fileadmin/templates/food_composition/documents/density_DB_v2_0_01.pdf) forneceu 6 registros pontuais de densidade, com pagina e identificador bibliografico.
[NIST](https://www.nist.gov/pml/owm/metric-household) documenta capacidades arredondadas, mantidas separadas das premissas do app.
TBCA foi inspecionada na rodada 02: restricoes de reutilizacao registradas, sem valores importados. Ver [curadoria e decisoes da rodada 02](CURATION-02.md), incluindo conflitos de utensilios, nomes internacionais e rejeicao de dado inconsistente de polvilho.

## Proximas lacunas

[Rodada 09](CURATION-09.md): equivalencias diretas do MVP e derivacao controlada do acucar. Mel, acucar, sal e all-purpose flour entram com escopo estrito; amido de milho e manteiga ficam adiados.

[Rodada 08](CURATION-08.md): decisoes finais de aproximacao por rotulo para MVP. Farinha de trigo comum brasileira em xicara entra como `aprox.`; polvilho doce/azedo em colher nao converte automaticamente.

[Rodada 07](CURATION-07.md): politica de enchimento de medida e uso de rotulos. Fecha que referencia de rotulo sem enchimento nao resolve `rasa`/`cheia`, mas pode alimentar aproximacao aprovada para entrada sem enchimento.

[Rodada 06](CURATION-06.md): sete rotulos brasileiros adicionados para farinha de trigo comum, polvilho doce e polvilho azedo. Eles avancam a curadoria brasileira, mas continuam bloqueados por metodo de medida/rotulagem.

[Rodada 05](CURATION-05.md): perfis de utensilio e selecao primaria inicial. Mel, acucar branco granulado, sal fino/table salt e all-purpose flour entraram como candidatos primarios de pesquisa; amido de milho, farinha de trigo generica e polvilhos foram adiados por divergencia ou falta de fonte. A rodada 06 atualiza parcialmente esse status para farinha e polvilhos.

[Rodada 04](CURATION-04.md): nove porcoes USDA importadas e conferidas no arquivo oficial SR Legacy. Esta rodada sucede o status sem importacao da rodada 03.

[Rodada 03](CURATION-03.md): FoodData Central registrado como fonte prioritaria de pesquisa com CC0 declarado; criterios de importacao offline e seis cenarios em espanhol documentados. Nenhum valor novo importado ou liberado nesta rodada.

Equivalencias brasileiras para polvilhos, goma hidratada e queijo meia cura; acucar refinado/cristal versus nomes internacionais; dados de ingredientes em mercados hispanicos; perfis regionais completos; fontes e direitos de reutilizacao; corpus internacional de receitas.
O inventario nao promete cobertura universal. O objetivo e medir conversoes corretas e necessidade de perguntas por mercado.
