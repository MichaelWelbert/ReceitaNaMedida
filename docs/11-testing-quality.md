# Testes e Qualidade

## Dominio

- Conversao de massa e volume dentro da mesma grandeza sem ingrediente.
- Celsius/Fahrenheit com formula e arredondamento separados.
- Massa/volume nas duas direcoes com densidade conhecida.
- Solicitacao de ingrediente somente quando necessario.
- Unidade ja definida nao solicita nova confirmacao.
- Tipo de colher e perfil regional influenciam volume corretamente.
- Referencia de rotulo com enchimento nao informado nao converte entrada explicitamente rasa, cheia, bem cheia ou compactada.
- Aproximacao baseada em rotulo so aparece quando a curadoria aprovou a combinacao e sempre preserva o texto original.
- 1/2 xicara de farinha de trigo comum brasileira gera aprox. 50 g no MVP.
- 1 colher de sopa de polvilho doce ou azedo nao gera 20 g automaticamente no MVP.
- 4 colheres de sopa de acucar branco granulado gera aprox. 50 g no MVP pela derivacao aprovada de teaspoon.
- Fracoes, decimais, entradas invalidas e limites numericos.
- Aproximacao identificada e manter original sem falso sucesso.
- Busca por aliases, erros de escrita e ambiguidades.
- Recalculo sem reutilizar valor arredondado.

## Contratos e Android

Cobrir criterios da ADR-0027: numeros ambiguos/invalidos, valores pequenos, formato kg/l, recalculo sem acumulacao e rendimento em paes/intervalo. Testar salvamento e restauracao do rascunho; forma quando entrar na etapa de entrega.

Validar modo gramas e ml e multiplicador usando ADR-0025: liquidos sem densidade, ovos/pacotes sem pendencias, observacoes preservadas e fator aplicado antes do arredondamento.
Usar o fixture em catalog/MVP-INGREDIENTS.md como aceite obrigatorio do catalogo MVP, incluindo acucar aprox. 101 g ao dobrar.

Seeds com unidades, fontes e densidades validas; IngredientRepository; PreferencesRepository; ConversionHistoryRepository.
Persistencia Room/DataStore e migrations; ViewModels com repositorios falsos; Compose quando houver UI.

## Padroes

Codigo em ingles, textos em resources, dominio puro, componentes stateless e Screen fina.
Criterios de aceite verificados antes de concluir feature. Specs e regras atualizadas.
Testar parser de ingredientes, preservacao de linhas/observacoes, alternativas, pesos explicitos, revisao pontual e conversao parcial. Usar o exemplo do usuario como fixture de aceite. Nao exigir OCR/PDF para validar entrada textual.
