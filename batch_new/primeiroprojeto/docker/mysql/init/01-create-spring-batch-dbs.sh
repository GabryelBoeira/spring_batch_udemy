#!/bin/bash
# Executado pelo MySQL só na primeira subida (volume vazio).
# Cria os bancos dos dois projetos e dá ao usuário da aplicação (MYSQL_USER)
# acesso somente a eles:
#   - spring_batch      -> batch_new
#   - spring_batch_old  -> batch_old (controle do Spring Batch)
#   - spring_batch_old_app -> batch_old (dados da aplicação)
set -e

DATABASES=(
  "${DB_NAME:-spring_batch}"
  "${DB_NAME_OLD:-spring_batch_old}"
  "${DB_NAME_OLD_APP:-spring_batch_old_app}"
)

SQL=""
for db in "${DATABASES[@]}"; do
  SQL+="CREATE DATABASE IF NOT EXISTS \`${db}\`;"
  SQL+="GRANT ALL PRIVILEGES ON \`${db}\`.* TO '${MYSQL_USER}'@'%';"
done
SQL+="FLUSH PRIVILEGES;"

MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket -uroot -e "$SQL"
