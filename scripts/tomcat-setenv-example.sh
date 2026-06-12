#!/usr/bin/env bash
# Copy this file to: $CATALINA_BASE/bin/setenv.sh
# Then copy tomcat/.env to: $CATALINA_BASE/conf/devops-profile.env
# Tomcat reads setenv.sh automatically when catalina.sh starts.

ENV_FILE="${DEVOPS_PROFILE_ENV_FILE:-${CATALINA_BASE:-/opt/tomcat}/conf/devops-profile.env}"

if [ -f "$ENV_FILE" ]; then
  set -a
  # shellcheck disable=SC1090
  . "$ENV_FILE"
  set +a
fi

ENV_DIR="$(dirname "$ENV_FILE")"
ENV_NAME="$(basename "$ENV_FILE")"

export CATALINA_OPTS="$CATALINA_OPTS -DAPP_DOTENV_DIR=$ENV_DIR -DAPP_DOTENV_FILE=$ENV_NAME"
export CATALINA_OPTS="$CATALINA_OPTS -Xms256m -Xmx512m"
