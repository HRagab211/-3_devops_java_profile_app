#!/bin/bash
set -euo pipefail

exec > >(tee -a /var/log/user-data.log | logger -t user-data -s 2>/dev/console) 2>&1

MYSQL_ROOT_PASSWORD="__MYSQL_ROOT_PASSWORD__"
APP_DB_NAME="java_app"
APP_DB_USER="java_user"
APP_DB_PASSWORD="__APP_DB_PASSWORD__"
APP_DB_HOST="%"

echo "Starting MySQL provisioning..."

dnf update -y
dnf install -y mysql-server openssl

systemctl enable --now mysqld

for i in {1..30}; do
  if mysqladmin ping --silent >/dev/null 2>&1; then
    break
  fi
  sleep 2
done

if ! mysqladmin ping --silent >/dev/null 2>&1; then
  echo "MySQL failed to start"
  systemctl status mysqld --no-pager || true
  exit 1
fi

# Bind MySQL to all interfaces.
# AWS Security Group should restrict access to app01 only.
cat > /etc/my.cnf.d/99-custom-bind.cnf <<EOF
[mysqld]
bind-address=0.0.0.0
EOF

systemctl restart mysqld

mysql --protocol=socket -uroot <<SQL
ALTER USER 'root'@'localhost' IDENTIFIED BY '$MYSQL_ROOT_PASSWORD';

DELETE FROM mysql.user WHERE User='';

DELETE FROM mysql.user
WHERE User='root'
AND Host NOT IN ('localhost', '127.0.0.1', '::1');

DROP DATABASE IF EXISTS test;

DELETE FROM mysql.db
WHERE Db='test'
OR Db='test\\_%';

CREATE DATABASE IF NOT EXISTS \`$APP_DB_NAME\`
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS '$APP_DB_USER'@'$APP_DB_HOST'
IDENTIFIED BY '$APP_DB_PASSWORD';

GRANT ALL PRIVILEGES ON \`$APP_DB_NAME\`.* TO '$APP_DB_USER'@'$APP_DB_HOST';

FLUSH PRIVILEGES;
SQL

cat > /root/mysql_credentials.txt <<EOF
MYSQL_HOST=<db-private-ip-or-private-dns>
MYSQL_PORT=3306
MYSQL_DATABASE=$APP_DB_NAME
MYSQL_USERNAME=$APP_DB_USER
MYSQL_PASSWORD=$APP_DB_PASSWORD
MYSQL_ROOT_PASSWORD=$MYSQL_ROOT_PASSWORD
EOF

chmod 600 /root/mysql_credentials.txt

echo "MySQL provisioning completed."
systemctl status mysqld --no-pager
ss -lntp | grep 3306 || true