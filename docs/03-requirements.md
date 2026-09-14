# Requisitos

## Funcionais

- RF-001: receber quantidade, unidade de origem e unidade de destino.
- RF-002: solicitar ingrediente apenas para conversao massa/volume que exige densidade.
- RF-003: converter Celsius/Fahrenheit sem ingrediente.
- RF-004: usar unidade e perfil ja selecionados; esclarecer apenas ambiguidades que afetem o resultado.
- RF-005: buscar ingredientes por aliases pt/en/es, tolerando erros simples; confirmar candidatos ambiguos apenas quando necessario.
- RF-006: identificar aproximacoes e preservar a entrada quando nao houver conversao.
- RF-007: aceitar fracoes e decimais no campo numerico.
- RF-008: exibir resultado com unidade e arredondamento culinario.
- RF-009: persistir preferencias locais.
- RF-010: manter historico curto de conversoes.
- RF-011: separar idioma da interface de perfil de medidas.
- RF-012: receber lista de ingredientes em texto, reconhecendo quantidades, unidades e nomes.
- RF-013: converter a lista para a unidade escolhida, mantendo ordem, observacoes e texto original.
- RF-014: pedir apenas detalhes que afetem a conversao solicitada, permitindo concluir os demais itens.
- RF-015: aproveitar peso explicito e preservar pacotes/contagem sem exigir equivalencia.
- RF-016: oferecer modo gramas e ml, com liquidos em ml e secos em g.
- RF-017: multiplicar a lista inteira sem exigir rendimento; incluir contagem e embalagens mantendo unidades.
- RF-018: oferecer escala por rendimento conhecido, em porcoes ou unidades produzidas, como alternativa ao multiplicador.
- RF-019: exibir unidades convenientes no modo culinario, preservando precisao e destino explicito do conversor rapido.

- RF-020: salvar e restaurar rascunho local automaticamente, sem conta.
- RF-021: oferecer revisao contextual apenas quando o dado ausente afeta o calculo; permitir correcao voluntaria.

Esta lista inclui os dois caminhos do produto, conforme ADRs 0024 a 0030 e plano de telas v3. Forma tem contrato aprovado separado, com entrega ainda a definir.

## Nao funcionais

- Operacao offline com catalogo local.
- Dominio deterministico e testavel, sem dependencias Android.
- UI sem regras de calculo.
- Room com schemas e migrations; preferencias via DataStore.
- Estados recuperaveis para entrada invalida, dado ausente e persistencia indisponivel.
- Parser de ingredientes local e testavel; nenhuma dependencia de OCR ou backend para o fluxo textual.
