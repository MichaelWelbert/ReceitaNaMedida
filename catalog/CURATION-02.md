# Rodada 02: fontes brasileiras e identidade internacional

Data: 2026-09-13. Pesquisa e especificacao; nenhum dado novo liberado para o app.

## Decisoes

1. Nao incorporar automaticamente uma fonte por ser publica ou academica. A TBCA declara CC BY-NC-ND 4.0 e orienta contato para uso comercial. Bloquear sua distribuicao no app ate esclarecer autorizacao ou selecionar alternativa. Isto e um controle de liberacao, nao um parecer juridico.
2. Nao misturar perfis de utensilios. A metodologia TBCA informa colher de sopa de 11 ml e de cha de 4 ml; o perfil dos exemplos e 15/5 ml. Esses valores descrevem contextos diferentes, nao uma mudanca no padrao aprovado do produto.
3. Manter separadas medida rasa e cheia. Nao obter densidade dividindo o peso de uma colher cheia pela capacidade nominal da colher.
4. Nao importar traducao de uma tabela como alias automatico. A ficha brasileira de acucar refinado tem uma denominacao inglesa suspeita; ela nao demonstra equivalencia com icing sugar ou com todo white sugar.
5. Aceitar evidencia de nome independentemente da evidencia numerica: o fabricante PQ apresenta polvilho doce como sweet cassava starch e almidon dulce de yuca. Isso ajuda a revisar a identidade, mas nao comprova todos os sinonimos regionais nem uma densidade universal.
6. Rejeitar a equivalencia numerica da pagina PQ nesta consulta: a porcao declarada de 5 g acompanha 17 g de carboidratos. Nao adivinhar a correcao. Reabrir somente com rotulo ou esclarecimento consistente.
7. Nao exigir densidade para converter ou multiplicar uma quantidade ja em massa. Os 500 g de polvilho da receita do usuario continuam conversiveis mesmo enquanto sua equivalencia volumetrica estiver pendente.

## Fontes e rastreabilidade

- [TBCA: metodologia e condicoes de uso](https://www.tbca.net.br/), secoes Como Citar e medidas caseiras. Restricao registrada no JSON; nenhuma equivalencia importada.
- [TBCA BRC0007K: acucar refinado](https://www.tbca.net.br/base-dados/int_composicao_alimentos.php?n0REd3kv7e86D%2BViXWYUnQ%3D%3D=cwAya2y9UBmnF2fOnOsS%2Fg%3D%3D). Ficha inspecionada; mapeamento internacional pendente.
- [TBCA BRC0020L: sal refinado](https://tbca.net.br/base-dados/int_composicao_alimentos.php?n0REd3kv7e86D%2BViXWYUnQ%3D%3D=mMumSN3zUghexrRAiUSf0g%3D%3D). Diferencia enchimento; reutilizacao bloqueada.
- [Grupo PQ: polvilho doce](https://www.grupopq.com.br/produto/polvilho-doce/). Nomes conferidos em tres idiomas; equivalencia numerica rejeitada por inconsistencia interna. Nao implica rejeicao do produto.

## Cenarios de aceitacao para implementacao futura

| Entrada ou contexto | Resultado esperado |
| --- | --- |
| 500 g de polvilho doce, destino g, 2x | 1 kg; nenhuma pergunta sobre densidade |
| 2 pacotes de queijo parmesao, 2x | 4 pacotes; sem peso presumido |
| 1 prato cheio (350 g) de queijo, 2x | 700 g; usar massa explicita |
| Referencia de colher de 11 ml com perfil ativo de 15 ml | Nao aplicar diretamente nem trocar o perfil silenciosamente |
| Colher cheia com peso conhecido | Nao produzir densidade a partir do volume nominal |
| Nome traduzido conferido, equivalencia inconsistente | Reconhecimento pode ser revisado separadamente; conversao numerica permanece bloqueada |
| Fonte sem autorizacao de distribuicao resolvida | Nao incluir seus dados no pacote de producao |

Estes sao criterios documentados, nao testes de um motor ja implementado.

## Proxima prioridade

Buscar fontes reutilizaveis e coerentes para os ingredientes-base por mercado, incluindo mercados hispanicos; validar refinado/cristal, amidos, goma hidratada e queijos por estado. Resolver perfil e direitos antes de aumentar artificialmente a contagem de equivalencias. O inventario continua com 143 identidades candidatas e 16 referencias numericas em pesquisa, nenhuma pronta para producao.
