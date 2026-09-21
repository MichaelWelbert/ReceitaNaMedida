# Monetizacao por anuncios

Status: Implemented (configuracao de producao pendente)

## Objetivo

Monetizar o uso gratuito sem interromper o primeiro contato com o produto nem os fluxos de escrita, adaptacao ou consulta de receita.

## Elegibilidade comum

- Usuario Premium nao carrega, solicita nem exibe anuncios. O cliente espera o entitlement do backend antes de iniciar a politica de ads; a fonte definitiva de Premium ainda depende da validacao de Billing antes do lancamento.
- O aplicativo solicita o consentimento UMP antes de requisitar inventario de anuncios. Falha ou ausencia de formulario de consentimento nao bloqueia o uso do app.
- A sessao expira apos 30 minutos em segundo plano. Sao persistidos o contador total de sessoes, o instante em que o app foi para segundo plano e o ultimo App Open exibido.
- A primeira sessao nao exibe App Open ou intersticial. A partir da segunda sessao, ambos podem aparecer conforme suas demais regras. Anuncios integrados podem aparecer desde a primeira sessao quando o consentimento permite requisita-los.
- Nenhum formato espera carregamento para liberar uma rota, botao ou resultado. Falha, indisponibilidade ou expiracao remove o espaco ou continua o fluxo imediatamente.

## Formatos e pontos de exibicao

| Formato | Regra | Ponto |
| --- | --- | --- |
| App Open | sessao 2+, maximo uma vez por sessao e intervalo minimo de 4 h | retorno ao foreground, somente se ja estiver carregado |
| Intersticial | sessao 2+, maximo uma vez por sessao e somente se ja estiver carregado | `Concluir` do resultado de receita adaptada |
| Banner inline adaptativo | criativo em largura total, em contêiner com altura reservada para evitar salto de layout | fim da Home, Converter medida apos resultado, Converter receita, Minhas receitas e Configuracoes |
| Rewarded | apenas depois dos 5 usos Free base; maximo de 5 creditos por dia; callback do SDK antes do credito | dialog de limite de adaptacao |

Nao ha anuncios no onboarding, setup de medidas, resultado de receita adaptada ou detalhe de receita salva.

Todos os slots integrados exibem abaixo do contêiner a acao textual sublinhada para remover anuncios. Ela abre a oferta Premium; enquanto billing nao estiver configurado, a oferta informa de forma explicita que a assinatura ainda nao esta disponivel.

Em producao, o callback de Rewarded deve ser verificado por Server-Side Verification do AdMob antes que o backend conceda o credito idempotente. O callback local serve apenas para a integracao de desenvolvimento com os IDs oficiais de teste.

## Regras de navegacao

- `Concluir` no resultado tenta o intersticial elegivel e sempre retorna para Adaptar receita quando o anuncio fecha, falha ou inexiste.
- App Open somente usa inventario ja carregado. O app nunca permanece em splash ou Home aguardando a resposta da rede, nem mostra o formato tardiamente apos a tela ja estar em uso.
- Dialogs, sheets e navegacao do sistema mantem precedencia: anuncios nao interceptam um retorno nem uma acao fora dos pontos permitidos.

## Configuracao por ambiente

- `debug` e `release` habilitam a infraestrutura com App ID e unit IDs de demonstracao oficiais do Google para validacao interna.
- Antes de distribuir no Google Play, `release` deve receber App ID e unit IDs reais por configuracao segura, alem da validacao de consentimento e Ad Inspector.
- `AdsConfig` e a unica fonte dos limites, chaves de placement e unit IDs. Nao sao aceitos IDs soltos nas telas.

## Observabilidade

O modulo registra em Logcat carregamento e falha dos formatos. A integracao com analytics deve adicionar os eventos `ad_requested`, `ad_loaded`, `ad_failed`, `ad_impression`, `ad_dismissed` e `ad_skipped`, sem texto de receita, identificador pessoal ou conteudo inserido pelo usuario.

## Criterios de aceite

- Na sessao 1, `Concluir` retorna sem intersticial e App Open nao aparece.
- O intersticial nunca aparece em salvar, compartilhar, converter medida, abrir receita ou navegar de volta.
- Sem rede ou sem fill, os espacos integrados mantem a altura reservada e a navegacao continua sem atraso.
- Depois de 30 minutos em segundo plano, a proxima abertura inicia nova sessao; antes disso, preserva a sessao atual.
- Um usuario Premium, quando a fonte existir, impede tambem a inicializacao do SDK.
