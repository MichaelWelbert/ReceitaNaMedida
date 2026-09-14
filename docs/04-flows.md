# Fluxos

Status: rebaselined para IA-first.

## A: Inicio

Tela simples com duas acoes principais:

- Converter um item.
- Adaptar uma receita.

Configuracoes ficam como acao secundaria.

## B: Conversao Rapida

1. Usuario escreve uma entrada livre.
2. Usuario escolhe destino ou usa preferencias salvas.
3. App envia a entrada ao `RecipeAiClient`.
4. Resposta estruturada passa por validacao.
5. Resultado aparece na mesma tela.
6. Baixa confianca abre revisao pontual ou erro recuperavel.

Conversao rapida usa o mesmo schema da receita completa, com um unico item.

## C: Adaptar Receita

1. Usuario cola ou digita a receita.
2. Usuario escolhe perfil culinario e preferencias de destino.
3. App envia entrada e destino ao endpoint.
4. Estado temporario mostra processamento.
5. Resposta IA e validada.
6. App navega para Receita Adaptada.

## D: Receita Adaptada

1. Exibir titulo quando identificado.
2. Exibir ingredientes convertidos por grupo.
3. Mostrar aproximacoes quando existirem.
4. Mostrar itens duvidosos com acao de corrigir.
5. Exibir temperatura e forma adaptadas quando presentes.
6. Exibir modo de preparo preservado/sincronizado quando presente.
7. Permitir multiplicador/rendimento local sem nova chamada IA.
8. Permitir compartilhar ou salvar no historico.

## Estados Auxiliares

- Processando receita.
- Corrigir item duvidoso.
- Alterar quantidade.
- Alterar rendimento.
- Usar outra forma.
- Erro de processamento.

Esses estados nao sao telas principais.

## Falhas

- Entrada vazia.
- Endpoint indisponivel.
- Timeout.
- JSON invalido.
- Resposta fora do schema.
- Confidence insuficiente.

Falhas nao apagam rascunho nem impedem o usuario de tentar novamente.
