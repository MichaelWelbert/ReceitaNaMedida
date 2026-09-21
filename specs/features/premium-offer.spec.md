# Oferta Premium

Status: Implemented (compra pendente)

## Objetivo

Apresentar a assinatura como um único destino consistente: sem anúncios, até 300 adaptações inteligentes por ciclo mensal e receitas salvas sem limite. Não há preço, produto ou compra local inventada antes de configurar Google Play Billing.

## Entrada

- A Home exibe o botão textual `Premium` antes das configurações.
- A ação `Remover anúncios` de cada slot integrado abre a mesma oferta.

## Oferta

- A oferta abre como `ModalBottomSheet`, ocupa no máximo 90% da altura e pode ser fechada por gesto, Back, toque fora ou botão de fechar.
- Conteúdo: identidade Premium, remoção de todos os anúncios, até 300 adaptações inteligentes por mês, receitas salvas sem limite e nota de cobrança pelo Google Play.
- O rodapé fica fixo enquanto o conteúdo superior pode rolar.
- A ação de assinar informa indisponibilidade até que produtos, preços, BillingClient e restauração de compra sejam configurados.

## Estado futuro

Quando houver produto ativo, o estado Premium deve vir da compra/restauração validada pelo backend e impedir toda chamada ao SDK de anúncios. O botão da Home deixa de aparecer para assinantes e a sheet passa a oferecer gerenciamento da assinatura na Google Play.
