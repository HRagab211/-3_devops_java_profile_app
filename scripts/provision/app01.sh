#!/bin/bash
set -euo pipefail

exec > >(tee -a /var/log/user-data.log | logger -t user-data -s 2>/dev/console) 2>&1

MAVEN_VERSION="3.9.16"
TOMCAT_VERSION="9.0.118"
TOMCAT_MAJOR="9"

echo "Starting app server provisioning..."

dnf update -y

dnf install -y \
  java-17-openjdk \
  java-17-openjdk-devel \
  curl \
  tar \
  gzip \
  ca-certificates

# ----------------------------
# Configure JAVA_HOME
# ----------------------------
JAVA_BIN="$(readlink -f /usr/bin/javac)"
JAVA_HOME_PATH="${JAVA_BIN%/bin/javac}"

cat > /etc/profile.d/java.sh <<EOF
export JAVA_HOME=$JAVA_HOME_PATH
export PATH=\$JAVA_HOME/bin:\$PATH
EOF

chmod +x /etc/profile.d/java.sh

# ----------------------------
# Install Maven manually
# ----------------------------
cd /opt

MAVEN_ARCHIVE="apache-maven-${MAVEN_VERSION}-bin.tar.gz"
MAVEN_URL="https://dlcdn.apache.org/maven/maven-3/${MAVEN_VERSION}/binaries/${MAVEN_ARCHIVE}"

if [ ! -d "/opt/apache-maven-${MAVEN_VERSION}" ]; then
  curl -fL "$MAVEN_URL" -o "$MAVEN_ARCHIVE"
  tar -xzf "$MAVEN_ARCHIVE"
  rm -f "$MAVEN_ARCHIVE"
fi

ln -sfn "/opt/apache-maven-${MAVEN_VERSION}" /opt/maven

cat > /etc/profile.d/maven.sh <<'EOF'
export MAVEN_HOME=/opt/maven
export PATH=$MAVEN_HOME/bin:$PATH
EOF

chmod +x /etc/profile.d/maven.sh

# ----------------------------
# Install Tomcat
# ----------------------------
groupadd --system tomcat || true

id tomcat >/dev/null 2>&1 || useradd \
  --system \
  --gid tomcat \
  --home-dir /opt/tomcat \
  --shell /sbin/nologin \
  tomcat

cd /opt

TOMCAT_PACKAGE="apache-tomcat-${TOMCAT_VERSION}"
TOMCAT_ARCHIVE="${TOMCAT_PACKAGE}.tar.gz"
TOMCAT_URL="https://downloads.apache.org/tomcat/tomcat-${TOMCAT_MAJOR}/v${TOMCAT_VERSION}/bin/${TOMCAT_ARCHIVE}"

if [ ! -d "/opt/${TOMCAT_PACKAGE}" ]; then
  curl -fL "$TOMCAT_URL" -o "$TOMCAT_ARCHIVE"
  tar -xzf "$TOMCAT_ARCHIVE"
  rm -f "$TOMCAT_ARCHIVE"
fi

ln -sfn "/opt/${TOMCAT_PACKAGE}" /opt/tomcat

chown -R tomcat:tomcat "/opt/${TOMCAT_PACKAGE}"
chmod +x /opt/tomcat/bin/*.sh

cat > /etc/systemd/system/tomcat.service <<EOF
[Unit]
Description=Apache Tomcat Web Application Container
After=network.target

[Service]
Type=forking

User=tomcat
Group=tomcat

Environment="JAVA_HOME=$JAVA_HOME_PATH"
Environment="CATALINA_HOME=/opt/tomcat"
Environment="CATALINA_BASE=/opt/tomcat"
Environment="CATALINA_PID=/opt/tomcat/temp/tomcat.pid"
Environment="CATALINA_OPTS=-Xms256M -Xmx512M -server"
Environment="JAVA_OPTS=-Djava.security.egd=file:/dev/./urandom"

ExecStart=/opt/tomcat/bin/startup.sh
ExecStop=/opt/tomcat/bin/shutdown.sh

Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

systemctl daemon-reload
systemctl enable --now tomcat

echo "App server provisioning completed."

java -version
/opt/maven/bin/mvn -v
systemctl status tomcat --no-pager