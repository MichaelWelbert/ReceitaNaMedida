# Escopo do MVP

Status: rebaselined para arquitetura IA-first conforme ADR-0031.

## Entram

- Inicio com duas intencoes principais: converter um item e adaptar uma receita.
- Onboarding de tres etapas na primeira abertura, seguido pela selecao obrigatoria do perfil de medidas.
- Setup inicial de perfil culinario, ja sugerido pelo pais do Locale do aparelho.
- Conversao rapida por ingrediente e medida original, com destino `minhas preferencias` ou unidade especifica, como gramas, ml, oz, fl oz, cups ou tbsp.
- Adaptacao de receita por texto colado ou digitado.
- Perfil culinario regional independente do idioma, sem overrides hibridos de unidades.
- Interpretacao remota por IA via endpoint controlado pelo projeto, seguida de deteccao
  de perfil de origem e conversao deterministica de medidas diretas no backend.
- Saida estruturada em JSON versionado, validada antes de chegar ao estado final da UI.
- Receita adaptada com titulo quando identificado, grupos, ingredientes convertidos e preparo preservado/sincronizado.
- Adaptacao de temperatura e tamanho de forma quando identificados e confiaveis.
- Preservacao de alternativas, opcionais, observacoes e texto original dos itens.
- Indicacao visual de aproximacao quando a conversao nao for exata.
- Incerteza culinaria aparece como aproximacao (`~`) ou preservacao da medida original, sem abrir fluxo obrigatorio de revisao.
- Ajustes locais apos a primeira resposta: 0,5x, 1x, 1,5x, 2x, rendimento e conversoes metricas simples.
- Resumo local das 5 conversoes rapidas mais recentes, receitas salvas e preferencias locais.
- Configuracoes simples: idioma, tema, perfil de medidas, dados locais e sobre.
- Monetizacao gratuita com anuncios: consentimento UMP, App Open e intersticial limitados
  por sessao, alem de slots integrados que colapsam quando nao houver inventario.
- Plano Free com cinco adaptacoes inteligentes diarias, mais ate cinco creditos Rewarded,
  e biblioteca de ate vinte receitas salvas.
- Oferta Premium com ate 300 adaptacoes por ciclo mensal, receitas salvas sem limite e sem anuncios.

## Nao Entram Como Nucleo do MVP

- Banco local amplo de ingredientes, medidas, aliases e densidades.
- Curadoria de centenas de equivalencias culinarias para viabilizar o fluxo principal.
- Parser local como fonte principal da interpretacao.
- Conversao volume/peso baseada em densidade local como comportamento principal.
- Operacao totalmente offline para interpretar receitas novas.
- Expor chave, prompt de producao ou provedor de IA no APK.
- Tela obrigatoria de conferencia de todos os ingredientes.
- Reescrever modo de preparo, melhorar tecnica culinaria ou inventar passos.

## Fora da Primeira Entrega IA

- Foto, screenshot e PDF em producao ampla.
- Backend com multiplos provedores em alta disponibilidade.
- Login, nuvem, sincronizacao de receitas e tela de compra Billing completa.
- Catalogo local completo como produto paralelo.
- Alemao, russo e outros idiomas alem dos primeiros testes pt/en/es.

Foto/PDF continuam no desenho do produto, mas entram depois da validacao do fluxo textual com schema, prompt, custo e qualidade medidos.

## Pendencias Para Implementar

- Montar corpus de pelo menos 100 entradas reais.
- Avaliar pelo menos dois modelos com o mesmo prompt e schema.
- Proteger o backend com rate limit e autenticacao simples do app antes de exposicao publica.
- Medir latencia, falhas e custo estimado por modelo no backend/evals.
