# Specs

Specs sao contratos de comportamento. Elas guiam implementacao, testes e revisao.

Status geral: rebaselined para arquitetura IA-first conforme ADR-0031.

## Estados

- Draft: contrato em detalhamento.
- Approved: comportamento aprovado; implementacao depende de etapa de entrega.
- Implemented: implementada e testada.
- Changed: precisa ser revisada.
- Superseded: historico substituido; nao orienta implementacao principal.
- Out of scope: preservada como historico, fora do escopo vigente.

## Specs Vigentes IA-First

- `features/design-system-and-home.spec.md`: implementado parcialmente.
- `features/ai-recipe-interpretation.spec.md`: implementado parcialmente.
- `features/ai-quick-conversion.spec.md`: implementado parcialmente.
- `features/settings-and-history.spec.md`: implementado parcialmente.
- `features/ads.spec.md`: implementado com IDs de teste; inventario e billing de producao pendentes.
- `features/premium-offer.spec.md`: oferta e navegacao implementadas; compra pelo Google Play pendente.
- `features/premium-and-limits.spec.md`: planos Free e Premium, cotas de IA, Rewarded e biblioteca.
- `features/pan-adaptation.spec.md`: opcional, etapa de entrega a definir.

## Evolucao de IA Implementada Parcialmente

- [ADR-0034](decisions/adr-0034-grounded-recipe-adaptation.md) e [arquitetura de requests](../docs/16-ai-request-architecture.md): prompt em camadas e preservacao de input aplicados ao backend textual. Evolucao de schema e avaliacao com corpus seguem pendentes.

## Specs Substituidas

Estas specs documentam o MVP local antigo e nao orientam mais o fluxo principal:

- `features/ingredient-library.spec.md`
- `features/recipe-import-text.spec.md`
- `features/recipe-review.spec.md`
- `features/recipe-adaptation.spec.md`
- `features/quick-conversion.spec.md`

Parser, catalogo, densidades e equivalencias locais podem continuar como legado tecnico, fallback ou fixtures, mas nao sao pre-condicao para implementar o MVP IA-first.

## Fonte de Verdade Atual

- `specs/decisions/adr-0031-ai-recipe-interpretation.md`
- `docs/02-mvp-scope.md`
- `docs/03-requirements.md`
- `docs/05-business-rules.md`
- `docs/10-implementation-roadmap.md`
- `docs/15-ai-migration-plan.md`
