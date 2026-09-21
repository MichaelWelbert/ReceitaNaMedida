# ADR-0039: Premium, entitlements e cotas de adaptacao

Status: Accepted

## Contexto

A adaptacao de receita usa IA e tem custo variavel. Um limite unico por instalacao nao diferencia o plano gratuito, creditos concedidos por Rewarded, a assinatura Premium ou a biblioteca de receitas salvas.

## Decisao

- Conversoes locais nao consomem cota.
- A politica comercial vem do Firebase Remote Config no servidor: uso base Free diario, bonus Rewarded diario, cota Premium mensal e receitas salvas Free. Os valores iniciais sao 5, 5, 300 e 20, com fallback somente na Function quando o Remote Config estiver indisponivel.
- Premium recebe a cota mensal configurada, receitas salvas ilimitadas e nenhum anuncio. Free pode criar ate o limite configurado de receitas salvas. Downgrade nunca remove receitas existentes; apenas bloqueia novos salvamentos enquanto o total estiver acima do limite.
- Firestore, por tras de Cloud Functions autenticadas e protegidas por App Check, e a autoridade para entitlement e uso. O cliente mantem somente um cache de apresentacao.
- Reservas e liberacoes sao transacionais: resultado valido consome um credito; falha sem resultado entregue devolve a reserva.
- Rewarded usa identificador de evento idempotente. Em producao, a concessao deve ser confirmada por Server-Side Verification do AdMob.
- Um callable de depuracao permite alternar Free/Premium apenas quando `ALLOW_DEBUG_ENTITLEMENTS` esta habilitado no ambiente. A tela que o chama so existe em builds debug.

## Consequencias

- O app passa a depender de `getUsage` antes de iniciar publicidade e recebe o novo saldo em cada adaptacao.
- BillingClient e a validacao de compras ainda sao requisitos operacionais para criar entitlement Premium de verdade.
- O rate limit tecnico continua separado das cotas de produto e usa somente `max_per_app`; os limites por pessoa pertencem inteiramente a politica comercial.
