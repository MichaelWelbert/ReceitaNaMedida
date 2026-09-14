# ADR-0003: VaiVolta como referencia direta

Status: Approved

## Contexto

O usuario definiu VaiVolta como referencia direta de estrutura, bibliotecas, organizacao de codigo, arquitetura e padroes de implementacao.

## Decisao

Receita na Medida deve reaproveitar os padroes do VaiVolta, adaptando apenas o necessario para o dominio culinario.

## Padroes adotados

- Docs vivas.
- Clean code.
- Packages `core/*` e `feature/*`.
- Screen fina.
- ViewModels com `StateFlow`.
- Repositories por interface.
- Room/DataStore quando aplicavel.
- Hilt no Android app.
- Compose e Material 3 para UI futura.
- Texto em resources.

## Diferencas intencionais

- UI fica em segundo plano ate layout final.
- O dominio principal e matematico/textual, entao regras e engines entram antes da UI.
