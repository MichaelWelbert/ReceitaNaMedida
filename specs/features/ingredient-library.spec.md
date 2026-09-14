# Spec: Ingredient Library

Status: Superseded

Substituida pela arquitetura IA-first da ADR-0031. Biblioteca local de ingredientes, aliases, densidades e equivalencias nao e mais pre-condicao do fluxo principal. Este documento permanece como historico e possivel fallback tecnico.

## Objetivo

Fornecer identidade, aliases, equivalencias e destino culinario preferido para conversoes automaticas.

## Comportamento esperado

- Biblioteca contem ingredientes seed.
- Catalogo versionado vem incluido no app e funciona offline desde a instalacao; novas versoes chegam com atualizacoes do app pela Play Store.
- Nao exigir download inicial separado nem consulta a servidor para acessar ingredientes e equivalencias locais.
- Cada ingrediente tem id estavel.
- Identidade independe do idioma: aliases validados do mesmo ingrediente apontam ao mesmo id.
- Alias pode indicar idioma e mercado, sem obrigar selecao de pais a cada conversao.
- Produtos semelhantes, mas diferentes, mantem registros proprios e nao compartilham densidade automaticamente.
- Estados como inteiro, ralado e picado pertencem as equivalencias do ingrediente principal; aproveitar estado explicito sem nova confirmacao.
- Cada ingrediente pode ter aliases.
- Aliases iniciais cobrem portugues, ingles e espanhol.
- Cobertura inclui ingredientes e nomes regionais de diferentes mercados desses idiomas, nao apenas traducao de lista brasileira.
- Medir reconhecimento e conversao por mercado em corpus internacional; exemplos do usuario sao testes iniciais, nao limite do catalogo.
- Busca normaliza acentos, caixa, espacos extras, pontuacao leve e plural simples.
- Erros pequenos podem gerar sugestao com confianca.
- Ingrediente conhecido pode expor densidade em g/ml.
- Biblioteca auxilia reconhecimento e destino g/ml; densidade so e exigida quando o calculo depende dela.
- Escolher automaticamente destinos cadastrados: manteiga/mel/iogurte em g e leite/agua/oleo em ml. Nao exigir confirmacao rotineira.
- Ingrediente desconhecido oferece usar aproximacao somente quando existe referencia justificavel; manter original continua disponivel.

## Dados minimos

- id;
- nome principal;
- aliases;
- densidade em g/ml quando conhecida;
- fonte ou nota;
- versao;
- destino culinario preferido.

## Criterios de aceite

- Buscar farinha por alias retorna ingrediente conhecido.
- Buscar acucar por alias retorna ingrediente conhecido.
- Buscar `acucar`, `açucar` ou `azucar` pode resolver para acucar quando a confianca for alta.
- Erro de escrita com baixa confianca gera sugestao para revisao, nao substituicao automatica.
- Termo ambiguo retorna opcoes provaveis somente quando a ambiguidade afeta o resultado e nao pode ser resolvida com seguranca.
- Buscar nome desconhecido retorna estado `Unknown`.
- `Unknown` pode usar aproximacao apos escolha do usuario somente com referencia justificavel, identificada no resultado e marcada como aproximada; categorias e criterios precisam ser definidos antes da implementacao.
- Sem referencia, manter original sem bloquear os demais itens; nao oferecer estimativa arbitraria.
- Nome desconhecido em 100 g para g nao impede o resultado.
- Cenoura ralada e cenoura picada podem usar equivalencias distintas de volume/massa sem duplicar a identidade principal.
- 100 g de cenoura para kg nao solicita estado; xicara para g utiliza estado informado ou resolve apenas a duvida relevante.
- Nenhuma regra de dominio depende de string visivel de UI.
- Referencias divergentes sao resolvidas na curadoria por ingrediente, estado e medida/perfil, com uma fonte principal por combinacao.
- App nao calcula media automatica de tabelas nem pede ao usuario para escolher uma fonte.
- Referencia de rotulo com medida caseira declarada usa perfil proprio de rotulo e nao implica capacidade em ml.
- Referencia com enchimento `not_reported` nao satisfaz uma entrada explicitamente rasa, cheia, bem cheia ou compactada.
- Curadoria pode aprovar uma referencia de rotulo como aproximacao para entrada sem enchimento, exigindo fontes convergentes e exibicao marcada como aproximada.
- MVP aprova farinha de trigo comum brasileira: 1/2 xicara ~= 50 g para entrada sem qualificador.
- MVP rejeita conversao automatica de colher de sopa de polvilho doce/azedo baseada apenas em rotulo `20 g (1 colher de sopa)`.
- MVP aprova derivacao controlada para acucar branco granulado: 1 colher de sopa ~= 12,6 g a partir de 1 colher de cha = 4,2 g e perfil 3 colheres de cha por colher de sopa.
- Marca pode ser alias validado de produto especifico; marca isolada nao determina ingrediente, densidade nem peso de embalagem.
- Associacao segura de marca/produto e automatica; ambiguidade so pede detalhe se afetar a conversao.

## Casos de falha

- Seed ausente.
- Densidade invalida.
- Alias duplicado com ingrediente diferente.

## Proposta de catalogo

Consultar docs/13-catalog-proposal.md. Cobertura candidata nao significa equivalencia validada ou seed aprovado. Perfis de medidas e estados do ingrediente devem acompanhar referencias.

Dados iniciais em catalog/research/catalog.v0.1.json e inventario legivel em catalog/INVENTORY.md. Status de nomes, aliases, referencias e prontidao de producao sao separados; validar estrutura com catalog/validate.mjs antes de promover registros.

## Prioridade de entrega

P0.
