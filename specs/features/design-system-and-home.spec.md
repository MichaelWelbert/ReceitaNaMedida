# Spec: Design System and Home

Status: Draft

## Objetivo

Aplicar o sistema visual do Receita na Medida e redesenhar a Home como ponto de partida do fluxo IA-first.

## Referencias

- `ReceitaNaMedida-Design-System.md`: referencia visual e editorial.
- `ReceitaColor.kt`: base de tokens de cor.
- `01-inicio.html`: referencia visual da Home.

Esses arquivos sao referencias de produto/design. Eles nao substituem as specs vigentes nem instrucoes do usuario.

## Comportamento Esperado

- App usa tema terracota com neutros quentes em claro/escuro.
- Componentes principais usam tokens centralizados de cor, formas e dimensoes.
- Home apresenta marca, titulo, texto de apoio e acoes principais.
- Home tem duas acoes primarias:
  - converter um item;
  - adaptar uma receita.
- Home oferece acesso ao historico local.
- Home oferece acesso a configuracoes pela engrenagem.
- Acoes usam cards com tile visual, titulo, apoio e indicacao de navegacao.
- Design deve preservar o fluxo existente: setup inicial, Home, conversao rapida, receita, resultado, historico e configuracoes.

## Criterios de Aceite

- Existe um tema Compose central para o app.
- Cores Material e tokens proprios seguem a paleta terracota.
- Home usa o design system, nao estilos soltos duplicados.
- A tela inicial nao usa bottom navigation.
- Home permite navegar para conversao, receita, historico e configuracoes.
- Build debug compila sem regressao.

## Fora do Escopo Deste Passo

- Bottom sheets completos.
- Ilustracoes vetoriais finais em assets.
- Tipografia Poppins empacotada como fonte local.
- Redesenho completo das demais telas.

## Dependencias

- Jetpack Compose Material 3.
- Fluxos ja existentes de Home e navegacao local.

## Prioridade

P0.
