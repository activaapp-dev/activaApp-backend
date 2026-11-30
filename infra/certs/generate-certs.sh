#!/usr/bin/env bash
# Genera certificados TLS self-signed para el entorno "producción-like" (solo demo).
# No usar en producción real: ahí se usan certificados de una CA de confianza.
set -euo pipefail
cd "$(dirname "$0")"

openssl genrsa -out ca.key 2048
openssl req -x509 -new -nodes -key ca.key -sha256 -days 365 -subj "/CN=ActivaApp-Demo-CA" -out ca.crt

openssl genrsa -out server.key 2048
openssl req -new -key server.key -subj "/CN=mongo-prod" -out server.csr
printf 'subjectAltName=DNS:localhost,DNS:mongo-prod,IP:127.0.0.1\n' > san.cnf
openssl x509 -req -in server.csr -CA ca.crt -CAkey ca.key -CAcreateserial \
  -days 365 -sha256 -extfile san.cnf -out server.crt
cat server.crt server.key > server.pem

chmod 644 ca.crt server.crt server.pem
chmod 600 ca.key server.key
rm -f server.csr
echo "Certificados generados en $(pwd): ca.crt, server.crt, server.pem"
