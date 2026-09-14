# Spec: Optional Pan Adaptation

Status: Approved

## Objetivo

Ajustar ingredientes para outra forma apenas quando solicitado. Aprovacao de comportamento nao define inclusao no MVP.

## Criterios de aceite

- Nao solicitar forma para converter unidades ou multiplicar quantidades.
- Sem referencia original, nao calcular fator de forma; demais operacoes continuam.
- Aceitar inicialmente redonda sem furo e retangular/quadrada comparaveis.
- Informar premissa de mesma altura de massa; validar dimensoes positivas e unidades consistentes.
- Formas com furo, irregulares ou profundidade incompativel nao recebem ajuste automatico.
- Usar proporcao de areas para casos suportados e comparaveis.
- Escolher forma substitui a escala de quantidade; nunca multiplicar fatores silenciosamente.

## Dependencias

Modelo de forma, calculo de area e motor de escala.

## Prioridade

F: opcional, etapa de entrega ainda a definir.
