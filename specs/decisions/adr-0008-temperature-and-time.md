# ADR-0008: Temperatura e tempo nao escalam

Status: Superseded

Substituida pela ADR-0023. O conteudo abaixo e historico e nao orienta a implementacao atual; consultar docs/05-business-rules.md para as regras vigentes.

## Contexto

Temperatura e tempo aparecem em receitas, mas nao se comportam como ingredientes. Aumentar porcoes ou trocar forma nao gera uma regra confiavel de escala automatica para forno e tempo.

## Decisao

Temperatura nao escala por porcao ou forma. Ela pode ser convertida entre Celsius e Fahrenheit quando o usuario solicitar mudanca de sistema.

Tempo de preparo ou forno nao escala automaticamente. O app pode mostrar uma nota discreta informando que o tempo pode variar quando houver alteracao grande de porcao ou forma.

## Consequencias

- `350 F` pode virar `177 C`.
- `35 minutos` continua `35 minutos`.
- O app evita prometer um ajuste tecnico que depende de forno, forma, altura da massa e ponto desejado.
