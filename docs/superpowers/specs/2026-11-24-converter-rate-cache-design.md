# Conversor — cache de cotação 12h

Data: 2026-11-24  
Status: aprovado

## Comportamento

- Ao abrir Conversor, prefetch não bloqueante das cotações (coroutine).
- Cálculo automático ao mudar valor ou moedas (sem botão Converter).
- Cache SQLDelight TTL 12h, pivot USD, pares BRL/USD/EUR.

## Dados

Tabela `exchangeRateCache(base, rates_json, fetched_at)`.
