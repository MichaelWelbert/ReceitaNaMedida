# Spec: Settings and History

Status: Implementado parcialmente

Implementado para setup inicial, preferencias locais, tema, perfil de medidas, limpeza confirmada de historico, lista recente de conversoes, receitas salvas e detalhe read-only de snapshot salvo. Permanecem pendentes refinamentos visuais e eventuais migracoes futuras de persistencia.

## Objetivo

Guardar preferencias basicas e facilitar repeticao de conversoes recentes.

## Comportamento esperado

- Na primeira experiencia, usuario passa por um setup de cozinha.
- Antes de qualquer escolha manual, idioma inicial segue o idioma do aparelho quando suportado (`pt`, `en`, `es`) e cai para `pt-BR` quando nao suportado.
- Antes de qualquer escolha manual, perfil inicial segue o idioma do aparelho: portugues -> Brasil, espanhol -> Paises em espanhol, ingles -> Estados Unidos.
- Tema inicial do app e claro.
- Usuario escolhe perfil de medidas como fonte principal das regras regionais.
- Usuario pode ativar preferencia de usar gramas/ml quando o perfil regional usa cups/colheres, sem alterar forno, forma ou idioma do perfil regional.
- Usuario escolhe idioma.
- Usuario pode escolher tema: sistema, claro ou escuro.
- Tela de Configuracoes segue layout agrupado do prototipo `06-configuracoes.html`.
- Tela de Configuracoes destaca o perfil de medidas em bloco proprio, com nome, descricao curta e tipo selecionado.
- Dialog de tema segue a estrutura visual do dialog de tema do VaiVolta.
- Dialog de perfil apresenta descricoes completas das opcoes regionais.
- Perfis regionais cobrem, no minimo, Brasil metrico, espanhol metrico, EUA culinario e preservacao original.
- App usa as preferencias como destino padrao em conversao rapida e adaptacao de receita.
- Conversao rapida ainda permite override local de unidade sem alterar as preferencias globais.
- App salva historico local curto de conversoes rapidas.
- Receitas adaptadas so aparecem em `Minhas receitas` depois que o usuario confirma salvar.
- Cada snapshot local preserva o resultado apresentado no momento do salvamento.
- Snapshot deve incluir entrada original, destino aplicado, schema, data, aproximacao e itens convertidos.
- Usuario pode abrir uma tela de historico de conversoes a partir da Home e da tela de conversao rapida.
- Usuario pode abrir `Minhas receitas` a partir da tela de receita.
- Tela de historico lista conversoes rapidas recentes em ordem decrescente.
- Tela de Minhas receitas lista receitas salvas por data, com busca por nome, sem acao de excluir no topo.
- Tela de historico permite limpar todos os snapshots locais.

## Criterios de aceite

- Setup de cozinha aparece antes da Home quando ainda nao foi concluido.
- Setup de cozinha abre com a primeira opcao pre-selecionada a partir do idioma do aparelho.
- Ao concluir setup, app salva `kitchenSetupCompleted`.
- Ao reabrir o app com setup concluido, app abre direto no fluxo principal.
- Preferencias persistem ao reabrir o app.
- Alterar preferencias em Configuracoes muda o destino padrao dos proximos fluxos.
- Alterar tema em Configuracoes muda a aparencia do app e persiste ao reabrir.
- Sem preferencia salva, tema exibido e `Claro`, nao `Sistema`.
- Configuracoes mostra bloco destacado de perfil e secoes para idioma/aparencia, dados no aparelho e sobre.
- Configuracoes nao oferece unidade e temperatura como preferencias globais separadas quando essas regras ja fazem parte do perfil.
- Configuracoes mostra a preferencia de usar gramas/ml apenas em perfis que trabalham com cups/colheres.
- Historico guarda conversoes rapidas recentes.
- Receitas nao sao salvas automaticamente ao adaptar; entram em Minhas receitas apenas pelo fluxo Salvar.
- Historico mostra entrada original, snapshot textual, schema e indicador de aproximacao.
- Historico e salvo automaticamente apenas em respostas validadas com sucesso.
- Historico pode ser limpo.
- Ao limpar historico, lista fica vazia sem afetar preferencias.
- Atualizacao de prompt, schema ou modelo nao recalcula nem altera resultados ja salvos no historico.
- Abrir resultado historico apenas para consulta preserva o snapshot registrado.
- Snapshot de historico nao depende de nova chamada IA.
- Historico curto mantem no maximo `ConversionHistoryRepository.DEFAULT_LIMIT` conversoes rapidas recentes.
- Minhas receitas mantem no maximo `ConversionHistoryRepository.DEFAULT_LIMIT` receitas salvas recentes, separadas das conversoes rapidas.
- Preferencias influenciam sugestoes futuras sem bloquear escolhas manuais.
- Perfil de medidas e separado do idioma da interface, mas pode definir o idioma de saida quando o perfil regional exigir.

## Casos de falha

- Persistencia indisponivel.
- Dados locais corrompidos.
- Migration de preferencias falha.

## Dependencias

- `PreferencesRepository`.
- `ConversionHistoryRepository`.
- Persistencia local.
- `TargetPreset`.
- DataStore.
- Room.

## Prioridade

P2.
