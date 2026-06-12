# DevOps Profile WAR App

Modern Java Maven WAR application for Tomcat. It opens a real `index` page, not an API response.

## Stack

- Java 17
- Maven
- WAR packaging
- Tomcat 10.1+
- Jakarta Servlet 6
- JSP page UI
- MySQL via JDBC + HikariCP
- Memcached via SpyMemcached
- RabbitMQ via the official RabbitMQ Java client
- `.env` support via `dotenv-java`

## What the index page shows

When you open the application in the browser, the home page shows:

- Application name
- Profile card loaded from MySQL
- MySQL connection status
- Memcached connection status
- Cache HIT/MISS event
- Page hit counter stored in Memcached
- RabbitMQ connection status
- RabbitMQ publish/consume health event
- RabbitMQ queue name and message count
- Tomcat and Java runtime info

## Files added for environment configuration

```text
.env                         # local app env, good for running against local Docker services
.env.example                 # copy/reference file
tomcat/.env                  # Tomcat/server env template, e.g. db01/cache01/mq01
scripts/tomcat-setenv.sh     # Tomcat setenv.sh loader example
scripts/tomcat-setenv-example.sh
```

## Required environment variables

The app reads values in this order:

1. Real environment variables
2. Java system properties, for example `-DDB_HOST=db01`
3. `.env` file
4. Built-in defaults

```bash
APP_NAME="DevOps Profile WAR"
APP_ENV="local"

DB_HOST="db01"
DB_PORT="3306"
DB_NAME="profile_app"
DB_USER="profile_user"
DB_PASSWORD="profile_password"

MEMCACHED_HOST="cache01"
MEMCACHED_PORT="11211"

RABBITMQ_HOST="mq01"
RABBITMQ_PORT="5672"
RABBITMQ_USERNAME="profile_user"
RABBITMQ_PASSWORD="profile_password"
RABBITMQ_VHOST="/"
RABBITMQ_QUEUE="devops.profile.health"
```

For local testing on one machine, use:

```bash
DB_HOST="localhost"
MEMCACHED_HOST="localhost"
RABBITMQ_HOST="localhost"
```

## Prepare MySQL

Create the database and user manually, or run `db/init.sql`.

```bash
mysql -u root -p < db/init.sql
```

The app will also create the table `devops_profiles` automatically on first request if the database already exists.

## Optional local dependencies using Docker Compose

This starts MySQL, Memcached, and RabbitMQ:

```bash
docker compose up -d
```

RabbitMQ management UI:

```text
http://localhost:15672
```

Default local RabbitMQ credentials from `docker-compose.yml`:

```text
profile_user / profile_password
```

## Build the WAR

```bash
mvn clean package
```

Generated file:

```bash
target/devops-profile.war
```

## Deploy on Tomcat

Copy the WAR to Tomcat webapps:

```bash
sudo cp target/devops-profile.war /opt/tomcat/webapps/
```

Open:

```text
http://SERVER_IP:8080/devops-profile/
```

If you rename the file to `ROOT.war`, open:

```text
http://SERVER_IP:8080/
```

## Tomcat environment file setup

Copy the Tomcat env template:

```bash
sudo cp tomcat/.env /opt/tomcat/conf/devops-profile.env
sudo nano /opt/tomcat/conf/devops-profile.env
```

Copy the Tomcat `setenv.sh` loader:

```bash
sudo cp scripts/tomcat-setenv.sh /opt/tomcat/bin/setenv.sh
sudo chmod +x /opt/tomcat/bin/setenv.sh
sudo systemctl restart tomcat
```

The loader sources `/opt/tomcat/conf/devops-profile.env`, exports the variables, and also passes these JVM options to the app:

```bash
-DAPP_DOTENV_DIR=/opt/tomcat/conf
-DAPP_DOTENV_FILE=devops-profile.env
```

## Network tests from the Tomcat host

```bash
nc -vz db01 3306
nc -vz cache01 11211
nc -vz mq01 5672
```

For Memcached:

```bash
printf "version\r\n" | nc cache01 11211
```

For RabbitMQ:

```bash
curl -u profile_user:profile_password http://mq01:15672/api/overview
```

The management API test requires RabbitMQ management plugin/port `15672` to be exposed. The Java app itself uses AMQP port `5672`.

## Notes

This project targets Tomcat 10.1+ because it uses the Jakarta namespace: `jakarta.servlet.*`.
If you deploy to Tomcat 9, use a Java EE / `javax.servlet.*` version instead.
# -3_devops_java_profile_app
