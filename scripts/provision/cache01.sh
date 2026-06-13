#!/bin/bash
set -euo pipefail

exec > >(tee -a /var/log/user-data.log | logger -t user-data -s 2>/dev/console) 2>&1

MAVEN_VERSION="3.9.16"

echo "Starting cache01 provisioning: Java + Maven + Memcached"

dnf update -y

dnf install -y \
  java-17-openjdk \
  java-17-openjdk-devel \
  curl \
  tar \
  gzip \
  ca-certificates \
  memcached \
  libmemcached \
  nmap-ncat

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
# Install Maven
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
# Get EC2 private IP
# ----------------------------
TOKEN="$(curl -sS -X PUT http://169.254.169.254/latest/api/token \
  -H 'X-aws-ec2-metadata-token-ttl-seconds: 21600' || true)"

if [ -n "$TOKEN" ]; then
  PRIVATE_IP="$(curl -sS -H "X-aws-ec2-metadata-token: $TOKEN" \
    http://169.254.169.254/latest/meta-data/local-ipv4 || true)"
else
  PRIVATE_IP=""
fi

if [ -z "$PRIVATE_IP" ]; then
  PRIVATE_IP="$(hostname -I | awk '{print $1}')"
fi

# ----------------------------
# Configure Memcached
# ----------------------------
cat > /etc/sysconfig/memcached <<EOF
PORT="11211"
USER="memcached"
MAXCONN="1024"
CACHESIZE="128"
OPTIONS="-l $PRIVATE_IP -U 0"
EOF

systemctl enable --now memcached
systemctl restart memcached

# ----------------------------
# Final checks
# ----------------------------
echo "cache01 provisioning completed"

echo "Java version:"
java -version

echo "Maven version:"
/opt/maven/bin/mvn -v

echo "Memcached status:"
systemctl status memcached --no-pager

echo "Listening ports:"
ss -lntp | grep 11211 || true

echo "Memcached test:"
echo "version" | nc "$PRIVATE_IP" 11211 || true

cat > /root/cache01-info.txt <<EOF
CACHE01_PRIVATE_IP=$PRIVATE_IP
MEMCACHE_HOST=$PRIVATE_IP
MEMCACHE_PORT=11211
JAVA_HOME=$JAVA_HOME_PATH
MAVEN_HOME=/opt/maven
EOF

chmod 600 /root/cache01-info.txt

echo "Info saved to /root/cache01-info.txt"