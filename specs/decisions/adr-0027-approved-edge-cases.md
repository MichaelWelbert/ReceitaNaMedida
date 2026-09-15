# ADR-0027: Edge cases aprovados em conjunto

Status: Superseded

Substituida pela ADR-0031, ADR-0032 e ADR-0034. Edge cases vigentes agora devem ser avaliados contra schema IA, confidence, aproximacao/preservacao e ajustes locais posteriores.

## Decisao

O usuario aprovou os seis casos principais e tres de forma apresentados em conjunto:

- EC-20: numeros pelo contexto; perguntar somente se ambiguidade persistir. Erro de entrada fica local ao item.
- EC-21: aumentar casas para nao apagar quantidade positiva; 0,04 g nao vira 0 g.
- EC-22: recalcular da entrada original corrigida; 2x seguido de 3x significa 3x, nao 6x.
- EC-23: rascunho removido do escopo vigente pela arquitetura IA-first; nao orientar implementacao nova de recuperacao automatica.
- EC-27: serve 4 a 6 oferece multiplicador; rende 2 paes permite ajustar para 4 paes, sem inferir pessoas.
- EC-28: no modo automatico usar g/ml abaixo de 1000 e kg/l a partir de 1000; preservar precisao. Unidade explicitamente escolhida tem prioridade.
- EC-24: sem forma original nao calcular fator de forma; conversao e multiplicador continuam.
- EC-25: inicialmente redondas sem furo e retangulares/quadradas comparaveis, com premissa explicita de mesma altura de massa. Nao calcular automaticamente outros formatos ou profundidades incompativeis.
- EC-26: escala de quantidade e forma sao modos alternativos, sem acumular fatores.

## Consequencias

Prevalece sobre pendencias conflitantes na ADR-0026. Rendimento carrega unidade. A parte de rascunho foi removida do escopo vigente posteriormente.
Inclusao da forma no MVP continua a definir. Catalogo, limites numericos e estrategia/retencao de gravacao ainda precisam de detalhamento tecnico.
Aprovacao nao se estende a sugestoes nao apresentadas, como aplicar capacidade escolhida a todos os copos.
Nenhuma implementacao iniciada.
