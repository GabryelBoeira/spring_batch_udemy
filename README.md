# Spring Batch

Este curso é um guia completo sobre Spring Batch, um poderoso framework para o processamento de dados em lote. Ele é ideal para profissionais e estudantes de TI que precisam desenvolver e manter rotinas de processamento de dados robustas, escaláveis e resilientes.

# Está incluído no curso:

- Instruções detalhadas de configuração tanto para Linux como para Windows.
- Uma introdução ao framework Spring Batch.
- Teoria aliada à pratica com exemplos passo a passo.
- Projetos que resolvem problemas reais de empresas de software para aplicar os conceitos aprendidos.
- Exercícios com desafios práticos.
- Melhores práticas para o desenvolvimento de jobs Spring Batch.
- Realizar leitura, escrita e processamento de dados utilizando componentes do Spring Batch.

## Pastas do projeto

Com o objetivo de gerar manutenção de códigos legados neste curso foi separado o código em dois momentos:

- [batch_old](https://github.com/GabryelBoeira/spring_batch_udemy/tree/main/batch_old): Representa a versão anterior a Spring Batch 5.0.
- [batch_new](https://github.com/GabryelBoeira/spring_batch_udemy/tree/main/batch_new): Representa o código para versão superior a Spring Batch 5.0

## Configuração do banco de dados

Os projetos usam MySQL. Usuário e senha **não ficam no código**: são lidos de um arquivo `.env`, que está no `.gitignore` e nunca vai para o repositório. A aplicação usa um usuário próprio (`spring_batch_user`), com acesso só aos bancos dos projetos, e não o `root`.

### 1. Criar o `.env` de cada projeto

Cada projeto tem um modelo com os campos em branco. Copie e preencha com uma senha forte:

```bash
# batch_new
cd batch_new/primeiroprojeto
cp .env.batch_new .env

# batch_old
cd batch_old/PrimeiroJobSpringBatch
cp .env.batch_old .env
```

Use o mesmo `DB_USERNAME` e `DB_PASSWORD` nos dois arquivos. Para gerar uma senha forte:

```bash
openssl rand -base64 36 | tr -dc 'A-Za-z0-9' | head -c 32; echo
```

### 2. Subir o MySQL

**Opção A: MySQL novo com Docker Compose (recomendado)**

```bash
cd batch_new/primeiroprojeto
docker compose up -d
```

Na primeira subida o MySQL cria o usuário do `.env` com acesso aos bancos `spring_batch`, `spring_batch_app`, `spring_batch_old` e `spring_batch_old_app` (script em `docker/mysql/init`).

> Os scripts de inicialização só rodam com o volume vazio. Se você mudar usuário ou senha depois, recrie o volume com `docker compose down -v` (isso **apaga os dados**) ou use a opção B.

**Opção B: MySQL que já existe**

Conecte como `root` e crie o usuário uma vez, usando a mesma senha do `.env`:

```sql
CREATE USER 'spring_batch_user'@'%' IDENTIFIED BY '<senha do .env>';
GRANT ALL PRIVILEGES ON `spring_batch`.*     TO 'spring_batch_user'@'%';
GRANT ALL PRIVILEGES ON `spring_batch_app`.* TO 'spring_batch_user'@'%';
GRANT ALL PRIVILEGES ON `spring_batch_old`.* TO 'spring_batch_user'@'%';
GRANT ALL PRIVILEGES ON `spring_batch_old_app`.* TO 'spring_batch_user'@'%';
FLUSH PRIVILEGES;
```

Cada projeto usa dois bancos, definidos no `.env`:

| Projeto | Controle do Spring Batch (`DB_NAME`) | Dados da aplicação (`APP_DB_NAME`) |
|---|---|---|
| batch_new | `spring_batch` | `spring_batch_app` |
| batch_old | `spring_batch_old` | `spring_batch_old_app` |

### 3. Rodar os projetos

**batch_new** (Spring Boot 3, Java 21): lê o `.env` sozinho.

```bash
cd batch_new/primeiroprojeto
./gradlew bootRun
```

**batch_old** (Spring Boot 2.2, Java 8): também lê o `.env` sozinho.

```bash
cd batch_old/PrimeiroJobSpringBatch
./mvnw spring-boot:run
```

No IntelliJ, basta executar a classe principal: o `.env` é encontrado com a IDE aberta na raiz do repositório, em `batch_old`/`batch_new` ou na pasta do projeto. Variáveis de ambiente, se definidas, têm prioridade sobre o `.env`.

> O Spring Batch não executa de novo um job já concluído com os mesmos parâmetros. Para rodar outra vez, passe um parâmetro diferente, por exemplo `--args='execucao=2'` no Gradle ou `-Dspring-boot.run.arguments=execucao=2` no Maven.
