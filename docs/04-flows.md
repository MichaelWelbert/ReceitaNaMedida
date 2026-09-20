# Fluxos

Status: rebaselined para IA-first.

## A: Setup Inicial

1. App abre com idioma do aparelho quando suportado e perfil sugerido pelo pais do Locale.
2. Usuario confirma ou altera como costuma medir na cozinha.
3. App salva perfil regional, confirmacao explicita, idioma e tema.
4. Preferencias passam a ser o destino padrao dos fluxos.

## B: Inicio

Tela simples com duas acoes principais:

- Converter um item.
- Adaptar uma receita.

Configuracoes ficam como acao secundaria.

## Navegacao

- Cada tela principal aberta a partir de outra entra em uma pilha contextual. A seta da tela, o botao/gesto Back do Android e a acao de retorno usam a mesma operacao de volta.
- Home e a raiz do fluxo comum: Back nela delega o comportamento ao sistema. Converter medida, Adaptar receita e Configuracoes retornam ao destino que as abriu.
- O resultado da conversao rapida, dialogs de edicao/confirmacao e erros sao estados modais da tela atual. O Back fecha primeiro esse estado e nao cria uma nova entrada na pilha.
- Adaptar receita abre Receita Adaptada e Minhas receitas como ramos independentes. Receita Adaptada volta e conclui em Adaptar receita; Minhas receitas volta para Adaptar receita; Receita salva volta para Minhas receitas.
- Ao excluir uma receita salva, o app espera a persistencia confirmar a exclusao antes de fechar o detalhe e retornar a lista.
- Avancos entre telas usam transicao horizontal; retornos usam a direcao inversa. Onboarding usa o mesmo movimento entre paginas e a inicializacao faz fade para o primeiro destino.

## C: Conversao Rapida

1. Usuario informa ingrediente e medida original em campos separados, ou escreve uma entrada livre.
2. Usuario escolhe a unidade de destino para aquele item.
3. App envia a entrada ao `RecipeAiClient`, preservando campos separados quando existirem.
4. Resposta estruturada passa por validacao.
5. Resultado aparece na mesma tela.
6. Conversao validada entra no resumo de ate 5 conversoes recentes.
7. Aproximacoes aparecem marcadas no resultado; falhas tecnicas aparecem como erro recuperavel.

Conversao rapida usa o contrato proprio `measure-conversion-v2`; adaptacao de receita usa
`recipe-adaptation-v2`. Ambos chegam ao mesmo endpoint, mas nao compartilham um payload
ambiguo de destino.
Nao ha tela dedicada para historico completo de conversoes rapidas.

## D: Adaptar Receita

1. Usuario cola ou digita a receita.
2. App usa o perfil culinario salvo e o idioma do app como destino; usuario pode alterar o perfil quando quiser.
3. App envia entrada e destino ao endpoint.
4. Estado temporario mostra processamento.
5. Resposta IA e validada.
6. App navega para Receita Adaptada.

## E: Receita Adaptada

1. Exibir titulo quando identificado.
2. Exibir ingredientes convertidos por grupo.
3. Mostrar aproximacoes quando existirem.
4. Preservar medidas originais quando nao houver base suficiente para conversao.
5. Exibir temperatura e forma adaptadas quando presentes.
6. Exibir modo de preparo preservado/sincronizado quando presente.
7. Permitir multiplicador/rendimento local sem nova chamada IA.
8. Permitir salvar em `Minhas receitas` ou compartilhar uma unica imagem PNG vertical pelo share nativo. A imagem segue o template visual de exportacao: ingredientes a esquerda e preparo a direita; a coluna mais longa determina a altura, com rodape abaixo do conteudo completo e marca localizada.

## Estados Auxiliares

- Processando receita.
- Alterar quantidade.
- Alterar rendimento.
- Usar outra forma.
- Erro de processamento.

Esses estados nao sao telas principais.

## Falhas

- Entrada vazia.
- Endpoint indisponivel.
- Timeout.
- JSON invalido.
- Resposta fora do schema.
- Entrada sem conteudo culinario reconhecivel.

Falhas nao apagam o estado atual da tela nem impedem o usuario de tentar novamente.
