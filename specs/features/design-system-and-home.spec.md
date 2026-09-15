# Spec: Design System and Home

Status: Implementado parcialmente

Implementado para tema Compose, paleta, fonte Poppins, background compartilhado, Home edge-to-edge e cards principais com assets. Algumas telas ainda concentram composables em `MainActivity` e podem ser extraidas depois sem alterar comportamento.

## Objetivo

Aplicar o sistema visual do Receita na Medida e redesenhar a Home como ponto de partida do fluxo IA-first.

## Referencias

- `ReceitaNaMedida-Design-System.md`: referencia visual e editorial.
- `ReceitaColor.kt`: base de tokens de cor.
- `01-inicio.html`: referencia visual da Home.
- `/Users/letras/AndroidStudioProjects/VaiVolta/`: referencia direta de estrutura tecnica da Home, edge-to-edge e background compartilhado.

Esses arquivos sao referencias de produto/design. Eles nao substituem as specs vigentes nem instrucoes do usuario.

## Comportamento Esperado

- App usa tema terracota com neutros quentes em claro/escuro.
- Componentes principais usam tokens centralizados de cor, formas e dimensoes.
- Home usa componentes do design system para header, titulo, secoes e cards de acao.
- App usa a familia Poppins local trazida do VaiVolta no tema Compose.
- Home usa recursos de string localizados para portugues, ingles e espanhol.
- Telas podem usar um background compartilhado do design system com circulo superior decorativo parcialmente fora da area visivel.
- Home segue a estrutura de apresentacao da Home do VaiVolta: app edge-to-edge, status bar transparente, background compartilhado ao redor do Scaffold e conteudo ajustado por `WindowInsets.systemBars`.
- Home apresenta marca, titulo, texto de apoio e acoes principais.
- Titulo "O que voce quer fazer?" e texto de apoio sao conteudo solto da tela, fora de cards, seguindo `01-inicio.html`.
- Home tem duas acoes primarias:
  - converter um item;
  - adaptar uma receita.
- Card "Converter medida" usa o asset `ic_bottle.png`.
- Descricao do card "Converter medida" mostra tres medidas populares de acordo com o idioma do aparelho.
- Card "Adaptar receita" usa o asset `ic_list.png`.
- Tiles dos icones dos cards de acao usam a cor primaria, a mesma do mark no topo da Home.
- Home oferece acesso ao historico local por cabecalho de secao com acao "Ver tudo", nao por card dedicado.
- Home oferece acesso a configuracoes pela engrenagem.
- Acoes usam cards com tile visual, titulo, apoio, indicacao de navegacao e sombra propria do design system no estilo do `VVCard`.
- Texto de apoio dos cards de acao nao deve empurrar a indicacao de navegacao; quando necessario, quebra em ate duas linhas no espaco disponivel.
- Design deve preservar o fluxo existente: setup inicial, Home, conversao rapida, receita, resultado, historico e configuracoes.

## Criterios de Aceite

- Existe um tema Compose central para o app.
- Cores Material e tokens proprios seguem a paleta terracota.
- Tipografia Material usa Poppins local com pesos medium, semibold, bold e extrabold.
- Textos da Home nao ficam hardcoded no Compose; devem vir de `strings.xml`.
- Existe componente reutilizavel para o background com circulo superior, inspirado no componente do VaiVolta e adaptado a identidade do Receita.
- Home nao aplica padding do Scaffold como moldura visual; ela calcula os insets internamente, como a Home do VaiVolta.
- Home nao encapsula o titulo principal nem o cabecalho de historico em cards.
- Cards de acao usam componente de card do design system com sombra desenhada manualmente, equivalente ao padrao visual do VaiVolta.
- Home usa o design system, nao estilos soltos duplicados.
- MainActivity nao define componentes visuais especificos da Home; ela apenas compoe componentes do design system e conecta navegacao.
- A tela inicial nao usa bottom navigation.
- Home permite navegar para conversao, receita, historico e configuracoes.
- Build debug compila sem regressao.

## Fora do Escopo Deste Passo

- Bottom sheets completos.
- Ilustracoes vetoriais finais em assets.
- Redesenho completo das demais telas.

## Dependencias

- Jetpack Compose Material 3.
- Fluxos ja existentes de Home e navegacao local.

## Prioridade

P0.
