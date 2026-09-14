# Fluxos

## A: Conversao rapida

Um ingrediente por vez. Seu nome so e necessario quando afeta o calculo.

Informar quantidade, origem e destino; solicitar ingrediente apenas quando precisar de densidade; esclarecer unidade apenas se indefinida e relevante; exibir resultado.

## B: Lista de ingredientes

Todos os ingredientes de uma vez. Este e o significado de "receita inteira" no produto; nao inclui interpretar modo de preparo.

1. Usuario digita ou cola a lista.
2. App reconhece quantidades, unidades e ingredientes, mantendo o texto original.
3. Usuario escolhe o destino e quanto quer fazer: por porcoes com rendimento conhecido ou por multiplicador. Sem rendimento, oferecer multiplicadores sem exigir porcoes; 1x mantem quantidade.
4. App converte cada item com dados suficientes.
5. Mostra apenas as pendencias relevantes para essa conversao, permitindo correcao pontual ou manter original.
6. Entrega lista convertida com unidades convenientes, como 2 kg, preservando ordem, observacoes e itens nao convertidos.
7. Usuario pode voltar e ajustar entrada ou destino.

A revisao e contextual: nao existe conferencia obrigatoria de toda a lista. Permitir correcao voluntaria e resolver apenas informacoes relevantes ao destino.
Referencia conceitual vigente: references/plano_conceitual_telas_conversor_culinario_v3.html. Layout visual definitivo permanece pendente.

## Falhas parciais

Ingrediente desconhecido: aproximacao identificada conforme criterio definido ou manter original.
Copo sem capacidade: solicitar dado quando necessario, sem impedir os demais.
Pacote sem peso e contagem sem equivalencia: preservar unidades sem gerar pendencia; multiplicar a quantidade quando solicitado.
Texto nao reconhecido permanece disponivel para correcao.
Falha de historico nao invalida calculo concluido.

## Referencia

O plano v3 apresenta Inicio, Converter um ingrediente, Adicionar ingredientes, Escolher adaptacao, Lista adaptada e Configuracoes; Corrigir um item e um estado auxiliar.
A lista textual concretiza o segundo caminho. Porcoes e multiplicador sao modos alternativos de escala; foto/PDF e forma nao sao requisitos para converter.
