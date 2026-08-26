#!/bin/bash

set -euo pipefail

HOST_PORT=8090
ADMIN_USER=admin
ADMIN_PASSWORD=admin

docker run --name keycloak-server \
  -p "${HOST_PORT}:8080" \
  -e KC_BOOTSTRAP_ADMIN_USERNAME="${ADMIN_USER}" \
  -e KC_BOOTSTRAP_ADMIN_PASSWORD="${ADMIN_PASSWORD}" \
  quay.io/keycloak/keycloak:26.7.1 \
  start-dev

until curl -sf http://localhost:8090/realms/Artico/.well-known/openid-configuration > /dev/null; do
    echo "Waiting for Keycloak..."
    sleep 2
done

echo "Keycloak is ready!"
mvn spring-boot:run

echo "Spring Boot stopped."

echo %HTTP_PROXY%
echo %HTTPS_PROXY%
echo %NO_PROXY%

read -p "Press Enter to exit..."