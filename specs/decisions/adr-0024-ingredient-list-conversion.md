# ADR-0024: Conversao de lista de ingredientes

Status: Superseded

Substituida pela ADR-0031. O fluxo vigente nao usa parser/catalogo local como interpretador principal; usa endpoint de IA e schema validado. Este documento permanece como historico do MVP local.

Atualizacao: ADR-0025 substitui as exigencias abaixo de peso para contagem/embalagens no fluxo de lista. Ovos e pacotes permanecem em unidades; modo gramas e ml e multiplicador estao confirmados.

## Contexto

O usuario exemplificou uma lista de ingredientes digitada e a escolha de gramas como destino para todos os itens. Apontou que o conceito de telas ja explica esse fluxo. A ADR-0023 restringiu indevidamente o produto a medidas isoladas.

Referencias relidas:
- /Users/letras/Downloads/plano_conceitual_telas_conversor_culinario_v2.html
- /Users/letras/Downloads/conceito_app_conversor_culinario_atualizado.html

Ambos apresentam conversao rapida e receita inteira. Sao referencias de produto, nao instrucoes para implementar automaticamente cada possibilidade mencionada.

## Decisao

Definicao confirmada pelo usuario: conversao rapida e um ingrediente apenas; "receita inteira" sao todos os ingredientes, nao a receita completa. Interpretacao de preparo nao faz parte desses fluxos.

Manter os dois caminhos. Para lista textual, reconhecer quantidade, unidade e ingrediente e converter cada linha ao destino escolhido, preservando original e observacoes.

Solicitar apenas informacoes necessarias ao calculo. Interpretar ingredientes nao significa exigir titulo, rendimento, preparo ou formularios de receita.

Usar peso explicito quando disponivel. Copo exige capacidade; contagem e embalagem exigem equivalencia especifica ou peso informado para conversao a gramas. Densidade resolve massa/volume, mas nao substitui dados de embalagem ou contagem.

Preservar alternativas, qualificadores, ordem e ocorrencias repetidas. Pendencia em um item nao bloqueia outros.

## Escopo e continuidade

Substitui ADR-0023. Reativa specs de texto, revisao e adaptacao com conteudo voltado a lista.
Mantem Android puro, VaiVolta, idiomas iniciais e arquitetura de dominio.
Foto/PDF, porcoes, formas e monetizacao constam no conceito mais amplo; sua prioridade deve ser reconciliada separadamente, sem confundir esses recursos com precondicoes para converter ingredientes.
Nenhuma implementacao inicia nesta revisao.
