# Payments crypto example

A small, invented banking system used to show cryptography discovery. It is sample code: there is no real bank, no real
customer and no real key behind it.

It contains old, current and quantum-safe cryptography on purpose, so an inventory has something to find.

| Folder | What it is |
|---|---|
| `payments-service` | Java: signs payments and settlements, protects card data, talks to partner banks |
| `statements-service` | C#: signs statements and wraps archive keys |
| `fraud-scoring` | Python: fingerprints devices and caches scores |
| `certs` | Self-signed certificates made for this example. Their private keys were never stored here. |

Do not use any of this code in production.
