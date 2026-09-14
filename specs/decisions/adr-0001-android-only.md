# ADR-0001: Android-only sem KMP no MVP

Status: Approved

## Contexto

O app sera lancado apenas para Android. O usuario confirmou que nao teremos iOS e que podemos seguir a base do VaiVolta.

## Decisao

Usar Android puro no MVP, com modulo unico `:app`, seguindo a estrutura e as bibliotecas do VaiVolta.

## Consequencias

- Bootstrap fica mais simples.
- Projeto fica mais fiel ao VaiVolta.
- Room, DataStore, Hilt, Compose e Navigation entram sem adaptacao KMP.
- Dominio ainda deve ficar isolado e testavel por packages e interfaces.
- Se um alvo multiplataforma surgir no futuro, a migracao sera uma decisao nova.

## Estrutura aprovada

```text
br.com.receitanamedida
├── core
├── feature
└── navigation
```
