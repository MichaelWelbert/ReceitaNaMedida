# ADR-0023: Foco em conversao de medidas

Status: Superseded

Corrigida pela ADR-0024: a exclusao da lista textual foi interpretacao incorreta do assistente. O conteudo abaixo e historico, nao o escopo vigente.

## Contexto

O usuario esclareceu que o app converte medida X em Y, com entrada manual, sem precisar interpretar como uma receita e organizada. Autorizou revisar as decisoes anteriores sem nova aprovacao individual.

## Decisao

Quantidade, origem e destino definem o fluxo. Ingrediente so e necessario para densidade em massa/volume. Tipo de colher ou capacidade regional so precisa de esclarecimento quando estiver ausente e afetar o calculo. Uma selecao explicita nao exige confirmacao repetida.

Manter Android puro e os padroes do VaiVolta, biblioteca local, idiomas pt/en/es, precisao, arredondamento, preferencias e historico.

Retirar do escopo atual parser de receita, revisao de linhas, titulo, secoes, preparo, opcionais, intervalos, equivalencias extraidas de texto, porcoes e formas. Nao criar os modelos, contratos, SDKs ou tarefas correspondentes.

## Reconciliacao

- ADRs 0001-0003: mantidas, sobre Android, SDD e VaiVolta.
- ADR-0011: mantida para unidades suportadas; contagem fica fora do MVP. Detalhes de precisao minima ainda pendentes.
- ADRs 0004-0010 e 0012-0022: substituidas por esta decisao e pelas regras vigentes.
- Ingrediente desconhecido continua oferecendo aproximacao identificada ou manter original; criterio deterministico de aproximacao permanece pendente.
- Fracoes continuam no campo numerico, sem parser de receita.
- Idioma continua separado de perfil; nao detectar perfil por texto de receita.
- Aliases e ambiguidades continuam na busca condicional de ingredientes.
- Embalagens e contagem nao convertem sem equivalencia especifica; suporte fora do MVP.
- Temperatura continua conversao C/F; regras de escala e tempo deixam o escopo.

## Consequencias

Docs, specs ativas, arquitetura, dados, testes e roadmap devem seguir este escopo. Specs e ADRs retiradas ficam preservadas como historico explicitamente inativo.
Esta revisao e documental e nao autoriza iniciar implementacao.
