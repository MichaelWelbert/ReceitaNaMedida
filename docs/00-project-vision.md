# Visao do Projeto

Receita na Medida e um conversor culinario Android com dois fluxos: conversao rapida de um ingrediente por vez e conversao de todos os ingredientes de uma lista. Na lista, o usuario digita ou cola os ingredientes e escolhe uma unidade de destino; o app converte cada item.

"Receita inteira" significa a lista inteira de ingredientes, nao a receita completa com modo de preparo. Ambos os fluxos realizam a mesma operacao de conversao, para um item ou varios. Identificar o ingrediente continua sendo necessario apenas quando o calculo depende dele.

O app reconhece quantidades, unidades e ingredientes do texto, preservando observacoes. Nao exige titulo, rendimento ou modo de preparo para converter. O layout definitivo continua pendente.

O objetivo e facilitar o preparo quando faltam medidores: no modo gramas e ml, liquidos usam ml e secos usam g. Ovos e embalagens permanecem em unidades praticas. Fazer 2 receitas dobra as quantidades sem exigir rendimento.

## Principios

- Spec-Driven Development e clean code antes da implementacao.
- Solicitar apenas dados que alteram a conversao escolhida.
- Reutilizar escolhas explicitas, sem perguntar novamente.
- Dominio puro e testavel; UI fina e substituivel.
- Conversoes offline e deterministicas com dados locais.
- Nao inventar equivalencias; aproximacoes devem ser identificadas.

## Referencias

Os HTMLs em references sao base conceitual, nao requisitos obrigatorios.
VaiVolta e referencia direta de arquitetura, organizacao, bibliotecas e padroes.
Android puro, modulo unico :app, sem KMP. UI em segundo plano.
ADRs 0024 a 0030, docs/12-edge-cases.md e catalog/MVP-INGREDIENTS.md registram as decisoes vigentes.
Plano de telas atual: references/plano_conceitual_telas_conversor_culinario_v3.html. O prototipo references/html-prototype e historico e nao representa os requisitos atuais.
