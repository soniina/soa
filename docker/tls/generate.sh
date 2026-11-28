#!/bin/sh
# Один самоподписанный сертификат на все HTTPS-сервисы
set -e
cd /certs
if [ -f server.p12 ]; then
  echo "Сертификаты уже есть"
  exit 0
fi
apk add --no-cache openssl >/dev/null

keytool -genkeypair -alias server -keyalg RSA -keysize 2048 -validity 825 \
  -storetype PKCS12 -keystore server.p12 -storepass changeit \
  -dname "CN=localhost" \
  -ext "SAN=dns:localhost,ip:127.0.0.1,dns:human-being-service,dns:api-gateway,dns:heroes-rest-adapter"

cp server.p12 gateway.p12
keytool -changealias -alias server -destalias gateway -keystore gateway.p12 -storepass changeit

keytool -exportcert -rfc -alias server -keystore server.p12 -storepass changeit -file cert.pem
keytool -importcert -noprompt -alias server -file cert.pem \
  -storetype PKCS12 -keystore truststore.p12 -storepass changeit

openssl pkcs12 -in server.p12 -passin pass:changeit -nocerts -nodes -out key.pem
chmod 644 *.p12 *.pem
echo "Сертификаты созданы"
