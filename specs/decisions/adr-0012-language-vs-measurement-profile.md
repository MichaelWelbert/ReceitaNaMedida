# ADR-0012: Idioma separado de perfil de medidas

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

O app nao sera apenas pt-BR ou ingles. Deve comecar com portugues, ingles e espanhol, deixando russo, alemao e outros idiomas para etapas posteriores.

Idioma nao define sozinho o sistema de medidas. Uma receita em espanhol pode usar medidas dos EUA; uma receita em ingles pode usar gramas e ml; `cup`, `taza`, `Tasse` e `стакан` podem variar por regiao.

## Decisao

O app deve separar:

- idioma da receita/interface;
- perfil de medidas usado para interpretar unidades.

O parser tenta detectar o perfil automaticamente pelo texto. Se a ambiguidade regional afetar o resultado, o app pede confirmacao simples.

## MVP

- Portugues.
- Ingles.
- Espanhol.
- Separacao entre idioma e perfil de medidas desde a base.

## Perfis previstos futuramente

- Brasil/metrico.
- EUA.
- Metrico internacional.
- UK/Imperial.
- Australia/Nova Zelandia.
- Japao.
- Russia/CEI.
- Espanhol/LatAm/Espanha.
- Alemao/Europa.

## Consequencias

- Internacionalizacao fica preparada desde a base.
- O MVP fica menor e mais realista.
- O usuario nao precisa escolher um sistema complexo sempre.
- Unidades regionais deixam de ser hardcoded por idioma.
