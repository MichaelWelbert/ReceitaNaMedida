# ADR-0031: IA como Motor Principal de Interpretacao de Receitas

Status: aceito

## Contexto

O MVP inicial foi estruturado com parser local, catalogo de ingredientes e motor de conversao baseado em regras. Essa abordagem funciona para uma base controlada, mas cresce rapido em complexidade quando a entrada real inclui texto baguncado, receitas completas, abreviacoes, alternativas, grupos, foto, screenshot e PDF.

O novo direcionamento do produto e migrar para uma arquitetura em que a IA interpreta a entrada livre, estrutura os ingredientes e devolve uma resposta previsivel para o app validar e apresentar.

## Decisao

Usar IA como motor principal para interpretar e converter receitas, acessada sempre por endpoint controlado pelo projeto.

O app Android nao chama provedores de IA diretamente e nao contem chave de API. O app envia a entrada do usuario e o destino de medidas para um backend proprio. O backend chama o provedor de IA, valida a resposta e devolve um contrato versionado para o app.

## Consequencias

- Parser local deixa de ser o caminho principal e passa a ser fallback, apoio de testes ou ferramenta para casos offline simples.
- Catalogo amplo de ingredientes deixa de ser requisito central do MVP.
- Motor de densidades local deixa de ser responsavel principal por volume para peso.
- Conversoes metricas simples, escala, rendimento e forma continuam locais depois da resposta estruturada.
- Revisao humana deixa de ser etapa obrigatoria e passa a aparecer apenas para baixa confianca ou ambiguidade.
- Foto, imagem e PDF passam a alimentar o mesmo pipeline de interpretacao.
- A qualidade passa a depender de prompt, schema, validacao, avaliacao de modelos e controle de custo.

## Regras

1. O app nao deve expor chave de IA.
2. A IA deve retornar somente JSON valido em producao.
3. O contrato de resposta deve ser versionado.
4. Toda resposta deve passar por validacao de schema e sanidade.
5. Atualizacao posterior pela ADR-0034: baixa confianca culinaria normal nao gera revisao humana obrigatoria; a resposta deve usar aproximacao (`approximate=true`) ou preservar a medida original quando nao houver base suficiente.
6. O app nao deve inventar ingrediente, quantidade ou conversao ausente.
7. O modo de preparo pode ser sincronizado nas medidas, mas nao reescrito.

## Criterios de Aceitacao

- Existe schema Kotlin para a resposta estruturada.
- Existem fixtures JSON cobrindo texto limpo, texto baguncado, receita completa e ambiguidade.
- Existe cliente abstrato para o endpoint controlado.
- O contrato JSON possui fixtures/testes locais de parser e validacao.
- Antes de liberar IA real, pelo menos dois modelos sao avaliados com o mesmo prompt e schema.
