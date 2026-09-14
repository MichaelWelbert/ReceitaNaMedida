# Escopo do MVP

## Entram

- Conversao rapida: quantidade, unidade de origem e destino.
- Lista digitada ou colada: reconhecer quantidade, unidade e ingrediente por linha.
- Modo gramas e ml: liquidos em ml, ingredientes secos em g, contagem e embalagens preservadas.
- Multiplicador da lista, como fazer 2 receitas, sem exigir rendimento original.
- Ajuste alternativo por rendimento conhecido em porcoes ou unidades produzidas; intervalo de rendimento oferece multiplicador.
- Exibicao culinaria conveniente, como 2000 g em 2 kg, mantendo precisao interna.
- Revisao pontual, preservacao do original e resultado parcial sem perder itens.
- Aproveitar pesos explicitos, como prato cheio (350 g), sem exigir capacidade do prato.
- Preservar ovos e embalagens sem solicitar peso; multiplicar quantidades mantendo suas unidades.
- Massa, volume e temperatura Celsius/Fahrenheit.
- Ingrediente condicional para massa/volume.
- Biblioteca local de ingredientes com aliases, fontes e regras do contrato MVP em catalog/MVP-INGREDIENTS.md.
- Fracoes e decimais no campo de quantidade.
- Precisao interna separada do arredondamento de exibicao.
- Unidades regionais explicitamente identificadas.
- Preferencias e historico local curto.
- Rascunho local automatico para retomar ingredientes e ajustes sem conta.
- Portugues, ingles e espanhol inicialmente.

## Fora do escopo atual

- Exigir titulo, secoes ou modo de preparo para converter ingredientes.
- Importacao de imagem, OCR e PDF nesta etapa de especificacao do fluxo textual.
- Adaptacao por forma: opcional; prioridade e detalhes a reconciliar separadamente.
- Converter automaticamente embalagens ou itens contaveis para peso. Esses itens ja sao utilizaveis na cozinha.
- Login, nuvem, backend, IA, ads e billing.
- Russo, alemao e outros idiomas nesta primeira etapa.

O HTML e referencia conceitual, nao aprovacao automatica de todos os recursos. A exclusao anterior da lista textual foi um erro de interpretacao, nao uma decisao do usuario.

## Pendencias para implementar

- Transformar o contrato catalog/MVP-INGREDIENTS.md em seed tecnico do app.
- Definir categorias e criterio deterministico para aproximacao de ingrediente desconhecido.
- Definir limites numericos, precisao minima de exibicao e retencao do historico.
- Validar versoes compativeis das bibliotecas e package final.
