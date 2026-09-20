# ADR-0038: Monetizacao com anuncios controlada por sessao

Status: Accepted

## Contexto

O app precisa de monetizacao, mas receita e conversao sao tarefas concentradas. Exibir anuncios em qualquer transicao prejudicaria a previsibilidade do fluxo e o primeiro uso.

## Decisao

Usar Google Mobile Ads SDK com UMP, concentrado em `AdsCoordinator` e `AdsConfig`.

- O coordinator observa o ciclo de vida do processo, persiste a sessao e possui os formatos fullscreen.
- Os slots integrados sao componentes Compose e so ocupam espaco apos o SDK estar elegivel; nao ha placeholders permanentes.
- App Open requer sessao 2+, uma exibicao por sessao, cooldown de 4 h e ad previamente carregado.
- Intersticial requer sessao 2+, uma exibicao por sessao, ad previamente carregado e apenas o comando `Concluir` do resultado de receita.
- Premium deve cortar o SDK na origem. A interface de billing e a CTA de remocao de anuncios ficam para o marco de compras, porque ainda nao existe compra no produto.
- Desenvolvimento e release candidates usam somente IDs de demonstracao oficiais. Uma distribuicao no Google Play deve substituir esses IDs por inventario de producao.

## Consequencias

- O app pode validar os fluxos e a frequencia sem risco de trafego invalido em desenvolvimento.
- Lancamento com anuncios exige configurar App ID, unidades de producao, tela/fluxo de Premium, mensagens UMP no AdMob e instrumentacao de analytics.
- A politica fica testavel independentemente do SDK por `AdsEligibility`.
