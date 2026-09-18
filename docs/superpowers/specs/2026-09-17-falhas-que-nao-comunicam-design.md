# Falhas Que Nao Comunicam

Status: Aprovado, nao implementado.

Data: 2026-09-17.

Relacionado: [feedback dos limites na interface](2026-09-17-feedback-de-limites-na-ui-design.md).

## Problema

O usuario aperta o botao de adaptar e, pela sua percepcao, nada acontece.

O diagnostico inicial era ausencia de tratamento de erro. A investigacao mostrou outra
coisa: o erro **e** exibido, e existe indicador de carregamento. O que falta e tempo
tolerável e explicacao durante a espera.

Tres fatos medidos:

- Nao ha timeout configurado no cliente. O padrao do SDK do Firebase e 70 segundos, entao
  um destino inalcancavel deixa a tela em carregamento por mais de um minuto antes de
  qualquer mensagem.
- Uma adaptacao bem-sucedida levou 22 segundos. Encurtar a espera nao e opcao: cortaria
  chamadas legitimas.
- O `AndroidManifest.xml` declara apenas `INTERNET`. Sem `ACCESS_NETWORK_STATE`, o app nao
  consegue sequer perguntar se existe conexao antes de tentar.

Vinte e dois segundos de silencio parecem travamento. Os mesmos vinte e dois segundos com
explicacao parecem trabalho.

## Objetivo

Garantir que nenhuma acao importante falhe silenciosamente, e que a espera normal seja
legivel como espera, nao como defeito.

Fora de escopo: o mapa completo de erros dos dois fluxos, com escolha entre disclaimer,
snackbar, dialog e bottom sheet; e a bottom sheet de Premium. Ambos dependem de decisoes
que ainda nao foram tomadas e terao spec propria.

## Conexao Antes do Envio

O app passa a verificar se existe rede antes de disparar a chamada. Sem conexao, falha
imediata com mensagem propria, em vez de consumir o timeout inteiro para descobrir.

Exige `ACCESS_NETWORK_STATE` no manifesto. E uma permissao normal, nao pedida ao usuario em
tempo de execucao.

Esta verificacao nao cobre o caso que originou o problema: naquele, o aparelho tinha
internet e apenas o destino era inalcancavel. Ela cobre o cenario mais comum de falha real,
que e o usuario sem rede.

## Timeout Explicito

O callable passa a usar 45 segundos, contra os 70 do padrao.

O numero vem dos dados: 22 segundos medidos numa adaptacao real, com folga para receitas
maiores. A Function corta em 120 segundos, entao o cliente desistir antes evita que o
usuario espere pelo pior caso do servidor.

## Explicacao Durante a Espera

Passados 8 segundos de carregamento, o texto do botao muda para informar que a IA esta
lendo a receita e que isso leva alguns segundos.

E a mudanca que ataca o sintoma relatado. As outras tratam falhas; esta trata a espera
bem-sucedida, que e o caso mais frequente e hoje e indistinguivel de travamento.

O limiar de 8 segundos fica acima da duracao de uma resposta rapida, para nao piscar uma
mensagem desnecessaria em toda adaptacao.

## Auditoria dos Caminhos Silenciosos

Percorrer os dois fluxos — adaptar receita e converter medida — verificando que toda saida
de falha termina com o estado de erro preenchido e o carregamento encerrado.

O ponto de atencao sao excecoes lancadas fora do `runCatching` do cliente, que hoje
subiriam sem virar estado de interface: uma falha na autenticacao anonima antes da chamada,
ou um erro de serializacao do request.

O criterio de aceitacao e comportamental: para cada caminho de falha conhecido, existe um
teste que afirma que o estado resultante tem erro preenchido e `isLoading` falso.

## Mensagens

Uma string nova por idioma, nos quatro ja suportados (`values`, `values-en`, `values-es`,
`values-pt`): a de ausencia de conexao.

A espera prolongada reusa o espaco do texto do botao, entao precisa de uma string curta.

Falhas sem causa identificada continuam usando `error_ai_request_failed`, que ja existe. O
objetivo desta spec nao e uma mensagem especifica por causa — isso e o mapa de erros, que
vem depois — e sim que nenhuma falha termine sem mensagem alguma.

## Testes

A decisao de exibicao e logica pura e deve ficar fora dos Composables: quando mostrar a
mensagem de espera prolongada, e qual erro corresponde a ausencia de rede.

A verificacao de conectividade entra por uma interface fina, no mesmo padrao que o projeto
ja usa para o transporte do callable e para a autenticacao anonima, de modo que os testes
nao precisem do framework do Android.

## Riscos

Um timeout de 45 segundos pode cortar uma adaptacao legitima de uma receita muito grande,
que hoje terminaria em 60. O limite de 8.000 caracteres na entrada torna isso improvavel, e
o dado de uso real dira se o numero precisa subir.

A verificacao de conectividade responde sobre a interface de rede, nao sobre alcance real:
um aparelho conectado a um Wi-Fi sem saida para a internet passa na checagem e falha
depois, por timeout. Isso e aceito — a alternativa seria uma requisicao de teste antes de
cada envio.
