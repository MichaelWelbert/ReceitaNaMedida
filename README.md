# Receita na Medida

Projeto Android exclusivo. A fase atual e Spec-Driven Development: primeiro docs, specs, regras e arquitetura; depois implementacao.

O produto tem dois caminhos: conversao rapida e conversao de uma lista de ingredientes digitada ou colada para a unidade escolhida. O app reconhece quantidade, unidade e ingrediente e solicita apenas detalhes necessarios ao calculo. As decisoes vigentes estao nas ADRs 0024 a 0030, em docs/12-edge-cases.md e em catalog/MVP-INGREDIENTS.md. O plano de telas v3 representa os fluxos atuais.

## Referencias

- `references/plano_conceitual_telas_conversor_culinario_v3.html`: plano de telas atualizado com lista de ingredientes, revisao contextual, escala e unidades convenientes.
- `references/html-prototype/`: prototipo historico, com logica e fluxos superados. Nao usar como contrato de comportamento ou arquitetura.
- `/Users/letras/AndroidStudioProjects/VaiVolta/`: referencia direta de estrutura, bibliotecas, clean code, docs e padroes de implementacao.

## Estrutura atual

- `docs/`: documentacao de produto, arquitetura, regras, fluxos e roadmap.
- `specs/`: contratos de comportamento por funcionalidade e decisoes tecnicas.
- `catalog/`: inventario internacional e referencias em curadoria; ainda nao e seed de producao.
- `catalog/seed/mvp_catalog.v1.json`: seed tecnico inicial do MVP.
- `app/`: bootstrap Android com dominio inicial do conversor e testes.
- `references/`: materiais conceituais que ajudam a entender o produto, mas nao comandam a implementacao.

## Como rodar

Requisitos locais:

- Android Studio com SDK instalado.
- JDK 17 ou superior.

O arquivo `local.properties` e local da maquina e deve permanecer fora do Git. O Android Studio normalmente cria esse arquivo apontando para o SDK.

Comandos principais:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
node catalog/validate.mjs
```

O APK debug fica em `app/build/outputs/apk/debug/` depois do `assembleDebug`.

## Principio de trabalho

Nenhuma feature deve entrar em implementacao sem:

- spec criada ou atualizada;
- regra de negocio documentada;
- criterio de aceite claro;
- impacto em dados, servicos e persistencia avaliado;
- decisao de arquitetura registrada quando houver trade-off relevante.

## Leitura recomendada

1. `docs/00-project-vision.md`
2. `docs/01-vai-volta-reference.md`
3. `docs/02-mvp-scope.md`
4. `docs/03-requirements.md`
5. `docs/04-flows.md`
6. `docs/05-business-rules.md`
7. `docs/06-architecture-android.md`
8. `docs/10-implementation-roadmap.md`
9. `docs/12-edge-cases.md`: casos consolidados e propostas de solucao, separados por status.
10. `docs/13-catalog-proposal.md`: proposta inicial de cobertura, medidas, fontes e validacao do catalogo.
11. `docs/domain/conversion-engine.md`: contrato tecnico do motor de conversao.
