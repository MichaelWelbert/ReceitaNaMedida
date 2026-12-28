# Arquitetura Android

O Receita na Medida tem um módulo Android, `:app`, com Kotlin, Jetpack Compose e Hilt.
Os pacotes em `br.com.receitanamedida` se organizam em três camadas.

```text
presentation ───→ domain ←─── data
```

`MainActivity` inicia o Compose. `ReceitaNaMedidaApplication` inicializa os serviços do aplicativo.
O Hilt liga os contratos às implementações em `di`. A tarefa `:app:checkArchitecture`,
incluída no `check`, verifica a direção dos imports das camadas dentro do módulo.

## Por onde começar

| Mudança | Entrada do fluxo | Regra ou contrato |
| --- | --- | --- |
| Converter um ingrediente | `QuickConversionViewModel` | `ConvertIngredientUseCase`, `QuickConversionInput` |
| Adaptar uma receita | `AdaptRecipeViewModel` | `AdaptRecipeUseCase`, `RecipeRepository` |
| Alterar o rendimento | `AdaptRecipeViewModel` | `ScaleRecipeUseCase`, `RecipeScale` |
| Salvar uma receita | `AdaptRecipeViewModel` | `SaveRecipeUseCase`, `HistoryPolicy` |
| Abrir o histórico | `HistoryViewModel` | `ConversionHistoryRepository` |
| Alterar idioma, tema ou perfil | `SettingsViewModel` | `PreferencesRepository`, `MeasurementProfileRepository` |

### Apresentação

`presentation/navigation` mantém os destinos, a pilha de retorno e o ID da receita aberta.
As telas recebem valores e funções. A edição e a visualização da receita adaptada compartilham
o mesmo ViewModel para reter a receita original quando o usuário muda a escala.

`presentation/ui/shared` concentra elementos visuais usados por vários fluxos.
As telas encontram cores, tipografia e dimensões em `presentation/ui/theme`.
O coordenador de anúncios observa a Activity e chama o SDK em `presentation/ads`.
O compartilhamento usa o rendimento atual, monta a imagem e abre o seletor do
Android em `presentation/share`. A Activity fornece a função de escrita do PNG.

### Domínio

`domain/model` define entradas, resultados, unidades e registros do histórico.
Os contratos ficam em `domain/repository`. Os quatro casos de uso em
`domain/usecase/recipe` recebem suas dependências pelo construtor.
Os testes do domínio rodam na JVM sem inicializar Android, Room, Firebase ou Hilt.

A conversão de um ingrediente entrega o resultado antes de tentar registrar a prévia.
Se a gravação falhar, o ingrediente convertido continua disponível. Repetir a
solicitação consumiria outro crédito.

Na biblioteca, salvar é uma ação explícita. O título segue a ordem de preferência
do usuário, do título da receita adaptada e da primeira linha preenchida da entrada.
A aplicação só mostra a confirmação após a gravação. O ajuste de rendimento parte
sempre da receita original, inclusive para as alternativas dos ingredientes.

### Dados

`data/api/recipe` monta o pedido, autentica o cliente e chama a Function do projeto.
O adaptador lê e valida a resposta `recipe-ai-v1` e traduz as falhas para o domínio.
O servidor controla a IA e a cobrança de uso. `UsageStore` compartilha o saldo
recebido entre os fluxos. A chave do provedor de IA permanece no servidor.

`data/database` reúne Room, DAO e entidade. O arquivo `receita_na_medida.db` mantém
a versão 2 e a migração da versão 1. Os esquemas exportados ficam em
`app/schemas/br.com.receitanamedida.data.database.ReceitaNaMedidaDatabase/`.

`data/history` lê as receitas salvas em JSON e recupera o histórico antigo em texto.
O Room conta as receitas salvas e insere a nova dentro de uma única transação.
O histórico rápido conserva as cinco entradas mais recentes dessa categoria.
A limpeza automática preserva as receitas salvas.

O DataStore mantém preferências e sessões. As regras de frequência dos anúncios
ficam em `domain/ads`. O cache de compartilhamento em `data/share` grava o PNG e
remove imagens temporárias vencidas.

## Verificação

```sh
./gradlew :app:checkArchitecture :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

A suíte cobre regras de conversão e escala, falhas de rede, concorrência no Room,
abertura de dados antigos, restauração da navegação e uma interação Compose com
Robolectric. Os testes locais usam respostas controladas. Para validar uma
consulta real é preciso um ambiente configurado para as Functions do projeto.
