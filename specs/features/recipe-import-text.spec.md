# Spec: Ingredient List Text Import

Status: Superseded

Substituida por `ai-recipe-interpretation.spec.md`. O parser local de texto nao e mais o interpretador principal do MVP; permanece como legado, fallback ou fixture.

## Objetivo

Reconhecer quantidade, unidade e ingrediente de uma lista digitada ou colada.

## Comportamento

Preservar texto original, ordem, ocorrencias repetidas, observacoes e qualificadores.
Nao exigir titulo, rendimento ou preparo. Reconhecimento incerto permite correcao pontual.

## Criterios de aceite

- 500 g de polvilho doce reconhece quantidade 500, unidade g e nome.
- Marcadores de lista nao fazem parte do nome do ingrediente.
- 1 ou 2 ovos preserva duas alternativas; nao escolhe uma nem calcula media.
- 1/2 copo de oleo reconhece fracao e capacidade ainda indefinida.
- 1 colher (sopa) rasa de sal reconhece tipo explicito e qualificador rasa.
- 1 pacote de queijo ralado parmesao preserva embalagem e nome.
- 1 prato cheio (350 g) de queijo reconhece peso explicito da mesma quantidade.
- e/ou e observacoes entre parenteses permanecem no texto; nao duplicar quantidades.
- Linha nao reconhecida permanece no resultado para revisao.
- Ingredientes repetidos permanecem separados.
- 2 a 3 xicaras de farinha reconhece intervalo com limites 2 e 3, preservando original e distinguindo intervalo de soma ou alternativa.
- 2 pacotes de 50 g de queijo ralado distingue quantidade de embalagens (2) e peso por embalagem (50 g), sem interpretar 50 g como peso total.
- 1 xicara + 2 colheres de sopa de leite reconhece duas parcelas somadas do mesmo ingrediente, preservando original e sem confundir soma com alternativa ou equivalencia.

## Numeros e rendimento

- Reconhecer virgula, ponto e fracoes pelo contexto; ambiguidade persistente permite correcao local.
- 1/0 nao gera valor convertido; demais linhas continuam.
- Rende 2 paes preserva unidade de rendimento; serve 4 a 6 preserva intervalo sem escolher valor medio.

## Dependencias do parser

IngredientListParser, normalizacao numerica, aliases de unidades e ingredientes.

## Prioridade

P0.
