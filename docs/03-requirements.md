# Requisitos

Status: rebaselined para arquitetura IA-first.

## Funcionais

- RF-001: receber entrada livre para conversao rapida em linguagem natural.
- RF-002: receber receita completa ou lista de ingredientes em texto livre.
- RF-003: permitir selecionar um perfil regional fechado, independente do idioma da interface.
- RF-004: enviar entrada, tipo de entrada e destino estruturado para endpoint controlado do projeto.
- RF-005: receber resposta estruturada em contrato versionado.
- RF-006: validar schema, tipos, unidades e sanidade numerica antes de exibir como sucesso.
- RF-007: exibir ingredientes convertidos agrupados quando houver grupos na receita.
- RF-008: preservar texto original por item.
- RF-009: preservar alternativas e opcionais sem escolher silenciosamente.
- RF-010: marcar aproximacoes no proprio item.
- RF-011: preservar medida original quando nao houver base suficiente para converter.
- RF-012: preservar modo de preparo quando presente.
- RF-013: sincronizar quantidades no modo de preparo apenas quando a IA devolver texto adaptado confiavel.
- RF-014: aplicar multiplicadores locais sem nova chamada IA.
- RF-015: aplicar ajuste por rendimento conhecido sem nova chamada IA.
- RF-016: aplicar conversoes metricas simples locais depois da estruturacao.
- RF-023: detectar o perfil de origem somente por evidencias da receita, sem usar o
  perfil de destino como suposicao.
- RF-024: calcular no backend conversoes diretas de massa, volume e temperatura com
  regras regionais versionadas; preservar medidas que dependam de densidade ou origem incerta.
- RF-017: salvar apenas as 5 conversoes rapidas mais recentes e receitas salvas confirmadas pelo usuario, mantendo os dois tipos separados e sem tela completa para historico de conversoes.
- RF-018: compartilhar receita adaptada como uma unica imagem PNG vertical, com altura determinada pelo conteudo completo e marca localizada. Reproduzir o template HTML original, com ingredientes na coluna esquerda e preparo na direita, sem paginacao, truncamento ou texto adicional no share.
- RF-019: salvar preferencias locais de idioma, tema e perfil regional, registrando se o perfil foi escolhido manualmente.
- RF-021: em primeira abertura sem preferencias salvas, usar tema claro, idioma do aparelho quando suportado e perfil inicial sugerido pelo pais do Locale do aparelho.
- RF-022: apresentar onboarding de tres etapas antes da primeira selecao de perfil; usuarios que ja concluiram o perfil nao devem rever esse fluxo apos uma atualizacao.
- RF-020: apresentar erro recuperavel quando endpoint, schema ou modelo falhar.
- RF-025: aplicar cotas de adaptacao inteligente no backend sem afetar conversoes locais.
- RF-026: permitir ao Free cinco adaptacoes base diarias e mais cinco creditos diarios por Rewarded confirmado.
- RF-027: limitar novos salvamentos Free a vinte receitas sem apagar receitas existentes em downgrade.
- RF-028: aplicar entitlement Premium no backend para liberar 300 adaptacoes mensais, biblioteca sem limite e nenhuma publicidade.

## Nao Funcionais

- RNF-001: o APK nao contem chave de IA, prompt completo de producao ou segredo de provedor.
- RNF-002: chamadas de IA passam por backend controlado com rate limit.
- RNF-003: o contrato de resposta e versionado.
- RNF-004: UI nao implementa regra de interpretacao culinaria ou conversao regional.
- RNF-005: dominio e validadores continuam testaveis sem Android.
- RNF-006: testes de contrato devem funcionar com fixtures locais quando necessario.
- RNF-007: incerteza culinaria nao vira valor exato silencioso.
- RNF-008: historico salvo nao depende de recalcular resposta antiga.
- RNF-009: falhas de rede ou IA nao apagam o estado atual em memoria.
- RNF-010: plano, periodo e consumo de cota sao autorizados e atualizados atomicamente no backend.
- RNF-011: uma recompensa Rewarded e idempotente e, em producao, depende de verificacao server-side.

## Requisitos Substituidos

Os requisitos antigos de catalogo local, parser deterministico de ingredientes e banco de densidades deixam de orientar a implementacao principal. Eles podem sobreviver como fallback, testes, ferramentas internas ou comportamento offline simples, mas nao sao mais pre-condicao do MVP.
