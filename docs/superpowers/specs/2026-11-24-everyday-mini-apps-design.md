# Everyday — Hub e Mini Apps

Data: 2026-11-24  
Status: aprovado em brainstorming  
Base: scaffold KMP Android + Desktop (`docs/superpowers/specs/2026-11-24-everyday-kmp-scaffold-design.md`)

## Objetivo

Transformar o Everyday em hub de mini apps com top bar única, cards na Início e quatro utilitários (gastos, catálogo, senhas, conversor), mais um card de Perfil placeholder.

## Escopo

**Inclui**

- Remover bottom navigation e abas Explorar/Perfil como tabs
- Top bar com título da tela atual e voltar (oculto na Início)
- Início com cards: Gastos, Catálogo, Senhas, Conversor, Perfil
- Pacotes por feature em `composeApp` (`hub`, `expenses`, `catalog`, `passwords`, `converter`, `profile`)
- Persistência local SQLDelight (gastos e catálogo)
- Gerador de senhas sem persistência
- Conversor: temperatura e distância locais; moedas via API Frankfurter (sem API key)
- Permissão `INTERNET` no Android para o conversor de moedas
- Tema Deep Ink Teal mantido

**Fora de escopo**

- Auth / conta real no Perfil
- Sidebar desktop (descartada em favor de top bar em ambas as plataformas)
- Sincronização em nuvem
- iOS
- Módulos Gradle separados por feature

## Shell e navegação

- `Scaffold` + top bar (`title`, `navigationIcon` = voltar quando `screen != Home`)
- `sealed class EverydayScreen`: `Home`, `Expenses`, `Catalog`, `Passwords`, `Converter`, `Profile`
- Navegação por estado em memória (`var screen by remember`)
- Voltar na top bar retorna para `Home`
- Package: `com.everyday.app`

## Hub (Início)

Cards com título + descrição curta. Toque navega para a screen correspondente.

| Card | Destino |
|---|---|
| Controle de gastos | `Expenses` |
| Catálogo | `Catalog` |
| Gerador de senhas | `Passwords` |
| Conversor | `Converter` |
| Perfil | `Profile` |

## Mini apps

### Controle de gastos

- Modelo: valor, data, categoria, tipo (`Income` / `Expense`)
- UI: saldo atual no topo, lista de lançamentos, formulário para adicionar
- Saldo = soma(entradas) − soma(saídas)
- Persistido via SQLDelight

### Catálogo de livros/filmes

- Modelo: título, tipo (`Book` / `Movie`), status (`WantTo`, `InProgress`, `Done`), nota opcional 1–5 (obrigatória ao concluir)
- UI: lista filtrável por status, formulário criar/editar, ação concluir com nota
- Persistido via SQLDelight

### Gerador de senhas

- Controles: tamanho, incluir maiúsculas, números, símbolos
- Gera senha aleatória segura o suficiente para uso local
- Botão copiar para clipboard
- Sem persistência

### Conversor de unidades

- Seções: Temperatura (C ↔ F), Distância (km ↔ mi), Moeda (BRL, USD, EUR)
- Temp e distância: fórmulas locais, conversão imediata
- Moeda: HTTP via Ktor para API Frankfurter (`https://api.frankfurter.app`), exibe loading e erro
- Sem persistência de histórico

### Perfil

- Placeholder: nome do app, versão `0.1.0`, texto curto
- Sem login

## Dados e rede

- SQLDelight: schema compartilhado, drivers Android + Desktop JVM
- Repositórios: `ExpenseRepository`, `CatalogRepository`
- Ktor Client: OkHttp no Android, CIO no Desktop
- Sem DI framework: factories / singletons simples no common, com `expect`/`actual` só para path do banco e clipboard se necessário

## Ordem de entrega

1. Shell + Hub (cards + top bar + navegação)
2. Gerador de senhas
3. Conversor (local + API moeda)
4. Catálogo (+ SQLDelight base)
5. Controle de gastos

## Critérios de sucesso

1. Início lista os cinco cards e navega com top bar / voltar
2. Senha gera conforme opções e copia
3. Conversor atualiza temp/distância na hora e cotação com rede
4. Catálogo e gastos persistem após reiniciar o app
5. Saldo de gastos reflete lançamentos corretamente
6. Builds Android e Desktop continuam passando
