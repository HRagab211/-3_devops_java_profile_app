#!/usr/bin/env bash
set -euo pipefail
mvn clean package
printf '\nWAR generated at: target/devops-profile.war\n'
