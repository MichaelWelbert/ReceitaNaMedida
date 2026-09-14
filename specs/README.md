# Specs

Specs sao contratos de comportamento. Elas guiam implementacao, testes e revisao.

## Estados

- Draft: contrato em detalhamento; pode conter comportamentos ja aprovados e pendencias tecnicas explicitas.
- Approved: comportamento aprovado; implementacao depende de resolver pendencias tecnicas declaradas e da etapa de entrega.
- Implemented: implementada e testada.
- Changed: precisa ser revisada.
- Superseded: historico substituido; nao orienta implementacao.
- Out of scope: preservada como historico, fora do escopo vigente.

## Template

Cada spec deve conter:

- objetivo;
- contexto;
- comportamento esperado;
- regras aplicadas;
- criterios de aceite;
- casos de falha;
- dependencias;
- prioridade.

## Specs iniciais

- `features/quick-conversion.spec.md`
- `features/ingredient-library.spec.md`
- `features/recipe-import-text.spec.md`
- `features/recipe-review.spec.md`
- `features/recipe-adaptation.spec.md`
- `features/settings-and-history.spec.md`
- `features/draft-recovery.spec.md`
- `features/pan-adaptation.spec.md`: opcional, etapa de entrega a definir.

Os nomes recipe-* representam lista de ingredientes, revisao contextual e conversao em lote, nao interpretacao do preparo.
ADRs 0024 a 0030, docs/12-edge-cases.md e catalog/MVP-INGREDIENTS.md consolidam comportamento atual. ADRs historicas nao devem ser reativadas integralmente.

Plano de telas vigente: references/plano_conceitual_telas_conversor_culinario_v3.html. Casos residuais marcados Proposta nao sao criterios aprovados.
