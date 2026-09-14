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
- rascunho;
- preferencias;
- escala e rendimento;
- conversoes metricas simples;
- fallback e revisao manual.

OCR, PDF, ads e billing seguem como integracoes futuras, mas foto/PDF passam a fazer sentido dentro do mesmo pipeline do endpoint de IA.
