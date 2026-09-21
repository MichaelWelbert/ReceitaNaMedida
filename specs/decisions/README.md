# ADRs

Status geral: IA para interpretacao; conversoes diretas deterministicas no backend.

## Vigentes

- `adr-0001-android-only.md`: Android-only no MVP.
- `adr-0002-spec-driven-development.md`: spec-driven development.
- `adr-0003-vai-volta-as-reference.md`: VaiVolta como referencia de arquitetura Android.
- `adr-0011-culinary-rounding.md`: arredondamento de exibicao para ajustes locais.
- `adr-0031-ai-recipe-interpretation.md`: IA como motor principal.
- `adr-0032-local-post-processing-after-ai.md`: ajustes locais depois da resposta IA.
- `adr-0033-target-profile-and-user-preferences.md`: perfil de destino com preferencias do usuario.
- [ADR-0034](adr-0034-grounded-recipe-adaptation.md): request de IA em camadas para limpeza, organizacao, traducao e conferencia.
- [ADR-0036](adr-0036-measurement-profiles-v2.md): perfis culinarios regionais compartilhados.
- [ADR-0037](adr-0037-source-profile-and-deterministic-conversion.md): deteccao formal da origem e conversoes diretas no backend.
- [ADR-0038](adr-0038-ad-monetization.md): monetizacao com anuncios controlada por sessao.
- [ADR-0039](adr-0039-premium-entitlements-and-ai-quotas.md): planos, entitlements e cotas de adaptacao.

## Historicas ou Substituidas

ADRs 0004-0030 que tratam de parser local, catalogo, densidades, equivalencias, rotulos ou edge cases do motor local permanecem como historico. Elas nao orientam novas features do MVP IA-first salvo quando um documento vigente citar explicitamente um trecho como fallback.

## Regra de Leitura

Em conflito, prevalecem:

1. ADR-0031.
2. ADR-0032.
3. ADR-0033.
4. ADR-0034.
5. ADR-0036.
6. ADR-0037.
7. ADR-0038.
8. ADR-0039.
9. `docs/10-implementation-roadmap.md`.
10. Specs vigentes em `specs/README.md`.
