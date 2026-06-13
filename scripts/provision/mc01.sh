#!/bin/bash
set -euo pipefail

exec > >(tee -a /var/log/user-data.log | logger -t user-data -s 2>/dev/console) 2>&1

echo "Starting Memcached provisioning..."

dnf update -y
dnf install -y memcached libmemcached nmap-ncat curl

# Get EC2 private IP using IMDSv2, fallback to hostname IP.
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

cat > /etc/sysconfig/memcached <<EOF
PORT="11211"
USER="memcached"
MAXCONN="1024"
CACHESIZE="128"
OPTIONS="-l $PRIVATE_IP -U 0"
EOF

systemctl enable --now memcached
systemctl restart memcached

echo "Memcached provisioning completed."
systemctl status memcached --no-pager
ss -lntp | grep 11211 || true
echo "version" | nc "$PRIVATE_IP" 11211 || true