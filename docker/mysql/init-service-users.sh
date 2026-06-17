#!/bin/sh
set -eu

escape_sql_string() {
	printf "%s" "$1" | sed "s/'/''/g"
}

escape_identifier() {
	printf "%s" "$1" | sed 's/`/``/g'
}

required_var() {
	name="$1"
	value="$(eval "printf '%s' \"\${$name:-}\"")"
	if [ -z "$value" ]; then
		echo "Missing required environment variable: $name" >&2
		exit 1
	fi
}

required_var DHUB_DB_NAME
required_var DHUB_APP_DB_USER
required_var DHUB_APP_DB_PASSWORD
required_var DHUB_MIGRATION_DB_USER
required_var DHUB_MIGRATION_DB_PASSWORD

db_name="$(escape_identifier "$DHUB_DB_NAME")"
app_user="$(escape_sql_string "$DHUB_APP_DB_USER")"
app_password="$(escape_sql_string "$DHUB_APP_DB_PASSWORD")"
migration_user="$(escape_sql_string "$DHUB_MIGRATION_DB_USER")"
migration_password="$(escape_sql_string "$DHUB_MIGRATION_DB_PASSWORD")"

mysql --protocol=socket -uroot -p"$MYSQL_ROOT_PASSWORD" <<SQL
CREATE DATABASE IF NOT EXISTS \`$db_name\`;

CREATE USER IF NOT EXISTS '$app_user'@'%' IDENTIFIED BY '$app_password';
CREATE USER IF NOT EXISTS '$migration_user'@'%' IDENTIFIED BY '$migration_password';

GRANT SELECT, INSERT, UPDATE, DELETE ON \`$db_name\`.* TO '$app_user'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, DROP, INDEX, REFERENCES, CREATE TEMPORARY TABLES, LOCK TABLES ON \`$db_name\`.* TO '$migration_user'@'%';

FLUSH PRIVILEGES;
SQL
