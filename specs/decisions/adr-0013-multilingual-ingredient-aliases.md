# ADR-0013: Aliases multilíngues e erros de escrita

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Receitas podem vir de sites, WhatsApp, OCR ou digitacao manual. Ingredientes podem aparecer em portugues, ingles ou espanhol e tambem com erros de escrita.

## Decisao

A biblioteca de ingredientes tera ids canonicos e aliases em portugues, ingles e espanhol.

Antes de buscar, o app normaliza:

- acentos;
- maiusculas/minusculas;
- espacos extras;
- pontuacao leve;
- plural simples.

Erros pequenos podem gerar fuzzy match controlado. O app aplica automaticamente apenas quando a confianca for alta. Com baixa confianca, mostra sugestao para confirmacao na revisao.

## Consequencias

- `acucar`, `açucar`, `azucar` e `azúcar` podem apontar para o mesmo ingrediente.
- O app evita confundir ingredientes parecidos quando a confianca for baixa.
- Parser e revisao precisam carregar informacao de confianca do match.
