# Integracoes e Servicos

Status: revisado pela migracao para IA.

O MVP inicial era totalmente local. A nova direcao do produto muda essa decisao: a interpretacao e conversao culinaria principal passa a depender de um endpoint controlado pelo projeto.

## Endpoint de IA

O app Android nao chama GPT, Gemini, Claude ou outro provedor diretamente. Ele chama um backend do Receita na Medida.

Responsabilidades do backend:

- proteger chaves de IA;
- aplicar rate limit;
- montar prompt de sistema;
- chamar o provedor configurado;
- validar JSON de resposta;
- retornar contrato versionado para o app;
- registrar metricas de latencia, custo e falhas.

Responsabilidades do app:

- enviar entrada do usuario, tipo de entrada e destino estruturado;
- tratar loading, erro e retry;
- validar o contrato recebido;
- exibir receita adaptada;
- aplicar ajustes locais posteriores, como multiplicador e rendimento.

## Fora do APK

Nao colocar no APK:

- chave de IA;
- prompt completo de producao;
- segredo de provedor;
- regra de selecao de modelo;
- logica de custo/rate limit.

## Ainda Local

Continuam locais:

- historico curto;
- preferencias;
- escala e rendimento;
- conversoes metricas simples;
- fallback de erro tecnico.

OCR, PDF e billing seguem como integracoes futuras. Ads sao uma integracao local do Android,
com consentimento UMP, politica de sessao e unit IDs protegidos por ambiente; nao participam
do pipeline da IA.

## Evolucao Proposta

A [arquitetura de requests em camadas](16-ai-request-architecture.md), vinculada a [ADR-0034](../specs/decisions/adr-0034-grounded-recipe-adaptation.md), aplica limpeza, organizacao, traducao, conversao e conferencia pela IA em uma unica chamada. O backend mantem integracao e validacao do formato, sem motor culinario de conversao. O prompt em camadas e a preservacao de input ja foram aplicados ao runtime; evolucao de schema e avaliacao com corpus seguem pendentes.
