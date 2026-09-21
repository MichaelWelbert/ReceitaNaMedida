# Premium e limites de uso

Status: Implemented (Billing e verificacao SSV pendentes de configuracao de producao)

## Proposta de produto

Conversoes locais continuam livres para todos. O plano gratuito resolve conversoes e oferece adaptacoes inteligentes diarias; o Premium amplia a capacidade, remove publicidade e libera a biblioteca.

| Recurso | Free | Premium |
| --- | --- | --- |
| Conversoes locais | ilimitadas | ilimitadas |
| Adaptacoes inteligentes | limite diario configurado, com bonus via Rewarded | cota mensal configurada |
| Receitas salvas | limite configurado | ilimitadas |
| Publicidade | App Open, intersticial, inline e Rewarded | nenhuma |

Foto, screenshot e PDF permanecem fora do MVP. Texto digitado ou colado e a unica entrada de adaptacao inteligente.

## Cota de adaptacao

- Uma adaptacao e consumida somente depois de uma resposta valida da IA. Falha de rede, indisponibilidade do backend, timeout ou resposta fora do contrato devolve a reserva.
- Os limites comerciais sao resolvidos pela Function a partir do Firebase Remote Config: `free_daily_base`, `rewarded_bonus_limit`, `premium_monthly_limit` e `free_saved_recipes_limit`. Os defaults de emergencia existem somente no servidor.
- Com a politica inicial, o Free recebe cinco usos base por dia. Ao esgota-los, pode assistir a um Rewarded para liberar um credito; no maximo cinco creditos sao concedidos por dia, totalizando dez adaptacoes.
- Abrir ou fechar um Rewarded nao concede credito. A recompensa e registrada com um identificador de evento idempotente somente depois do callback do SDK.
- O Premium usa uma cota mensal de 300 e nao ve nem usa Rewarded.
- A Function e a autoridade para plano, periodo, saldo e consumo. O app apenas exibe o estado devolvido.
- Os bloqueios sao estados de dominio: `free_daily_limit`, `rewarded_limit` e `premium_monthly`. A UI escolhe a bottom sheet adequada, sem tentar a IA quando o acesso ja foi negado.
- Existe tambem um rate limit tecnico global (`max_per_app`) para proteger o backend. Ele nao substitui nem duplica as cotas comerciais de cada plano.

## Biblioteca

- Somente a acao explicita de salvar ocupa uma vaga.
- No Free, ao atingir 20 receitas, o salvamento e bloqueado e apresenta a oferta Premium. Excluir uma libera uma vaga imediatamente.
- No downgrade, receitas existentes nunca sao apagadas. Quando o total estiver acima de 20, continuam acessiveis, mas novos salvamentos ficam bloqueados ate voltar ao limite ou reativar Premium.

## Entitlement e ads

- O backend resolve `FREE` ou `PREMIUM` a partir do documento de entitlement associado ao UID autenticado.
- O cliente consulta o estado antes de iniciar a politica de ads. Um entitlement Premium desativa slots, App Open, intersticial e Rewarded antes de requisitar inventario.
- A oferta Premium mostra tres beneficios: sem anuncios, ate 300 adaptacoes por mes e receitas salvas sem limite.
- A compra real fica indisponivel enquanto nao houver produto configurado no Google Play, BillingClient, restauracao de compra e validacao do token no backend.

## Operacao antes do lancamento

- Configurar produto e preco no Google Play Console.
- Validar e persistir o entitlement no backend a partir da compra/restauracao.
- Configurar Server-Side Verification do AdMob para Rewarded e aceitar creditos apenas de callbacks verificados em producao.
- Substituir todos os IDs de teste do Google Mobile Ads por IDs de producao.
- Para validar o fluxo em desenvolvimento, habilitar temporariamente o parametro de Function `ALLOW_DEBUG_ENTITLEMENTS=true`. O seletor Free/Premium aparece apenas em builds `debug`, limpa o uso do UID de teste e nao deve ser habilitado em producao.

## Criterios de aceite

- Free consegue exatamente cinco adaptacoes sem Rewarded e, apos recompensas validas, no maximo dez no dia.
- Premium consegue no maximo 300 adaptacoes no ciclo mensal.
- Conversao de medida nao consulta nem consome a cota inteligente.
- Nenhuma falha tecnica sem resultado valido reduz o saldo.
- O usuario Free nao salva a 21a receita; o Premium nao possui limite de produto.
- Downgrade nao apaga receitas existentes.
- Premium nao inicializa nem exibe formato de anuncio.
