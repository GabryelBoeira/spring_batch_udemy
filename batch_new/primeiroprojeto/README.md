# Primeiro projeto Spring Batch (versão nova)

O curso usa uma versão antiga do Spring. Este projeto é um paralelo ao [batch_old](../../batch_old), para ver como o mesmo conteúdo fica em uma aplicação mais nova.

## Migração

Projeto migrado e executado com sucesso em 29/12/2026.

| | Antes | Depois |
|---|---|---|
| Java | 21 | 25 |
| Spring Boot | 3.5.5 | 4.2.1 |
| Spring Batch | 5 | 6.1.1 |
| Gradle | 8.14.3 | 9.9.4 |

O que mudou no código:

- O starter passou a ser `spring-boot-starter-batch-jdbc`, que grava o histórico dos jobs no banco.
- `Job`, `Step` e `ListItemReader` mudaram de pacote.
- `chunk(1, transactionManager)` virou `.chunk(1).transactionManager(transactionManager)`.

Em um banco já usado pela versão anterior, é preciso renomear uma tabela antes de executar:

```sql
RENAME TABLE spring_batch.BATCH_JOB_SEQ TO spring_batch.BATCH_JOB_INSTANCE_SEQ;
```
