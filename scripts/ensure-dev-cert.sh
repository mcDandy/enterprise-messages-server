#!/bin/sh
# Executed in the eclipse-temurin:21-jdk Docker service cert-init.
# Do not run this script directly on Windows; no local Java is necessary.
set -eu

cert_dir=/certs
keystore="$cert_dir/keystore.p12"
public_cert="$cert_dir/certificate.pem"
pass="${TLS_KEYSTORE_PASSWORD:?TLS_KEYSTORE_PASSWORD is required}"
host="${TLS_HOST:-localhost}"
export EMS_PROFILE="${EMS_PROFILE:-production}"
case "$EMS_PROFILE" in
  production|development) ;;
  *) echo "ERROR: EMS_PROFILE must be production or development." >&2; exit 1 ;;
esac
if [ "$EMS_PROFILE" = production ] && [ ! -f "$keystore" ]; then
  echo "ERROR: Production requires a managed TLS keystore at $keystore." >&2
  exit 1
fi

if [ "${#pass}" -lt 6 ]; then
  echo "ERROR: TLS_KEYSTORE_PASSWORD must contain at least 6 characters." >&2
  exit 1
fi

# Validate the address before touching existing certificate files.
export TLS_AUTO_REGENERATE_DEV_CERT="${TLS_AUTO_REGENERATE_DEV_CERT:-true}"
case "$TLS_AUTO_REGENERATE_DEV_CERT" in
  true|false) ;;
  *) echo "ERROR: TLS_AUTO_REGENERATE_DEV_CERT must be true or false." >&2; exit 1 ;;
esac
checker=/opt/ems/CheckDevelopmentCertificate.java
java "$checker" "$host"

mkdir -p "$cert_dir"
umask 077
work=$(mktemp -d "$cert_dir/.cert-init.XXXXXX")
trap 'rm -rf "$work"' EXIT
trap 'exit 1' HUP INT TERM

if [ -e "$keystore" ]; then
  status=0
  java "$checker" "$host" "$keystore" || status=$?
  case "$status" in
    0)
      # Always export from the real keystore, not a possibly stale PEM file.
      keytool -exportcert -rfc -storetype PKCS12 -alias ems-backend \
        -keystore "$keystore" -storepass "$pass" -file "$work/certificate.pem"
      chmod 644 "$work/certificate.pem"
      if ! cmp -s "$work/certificate.pem" "$public_cert"; then
        mv -f "$work/certificate.pem" "$public_cert"
      fi
      echo "Existing TLS keystore reused."
      exit 0
      ;;
    10) echo "Renewing EMS development certificate for TLS_HOST=$host." ;;
    *) echo "ERROR: Existing TLS keystore was not changed." >&2; exit 1 ;;
  esac
elif [ -e "$public_cert" ]; then
  echo "ERROR: Public certificate exists without its keystore; resolve this inconsistency manually." >&2
  exit 1
fi

san='SAN=DNS:localhost,IP:127.0.0.1,IP:10.0.2.2'
if [ "$host" != localhost ] && [ "$host" != 127.0.0.1 ] && [ "$host" != 10.0.2.2 ]; then
  if printf '%s' "$host" | grep -Eq '^[0-9]{1,3}(\.[0-9]{1,3}){3}$'; then
    san="$san,IP:$host"
  else
    san="$san,DNS:$host"
  fi
fi

echo "Generating DEV-ONLY self-signed TLS certificate for: $san"
keytool -genkeypair -alias ems-backend -keyalg EC -groupname secp384r1 -sigalg SHA384withECDSA \
  -storetype PKCS12 -keystore "$work/keystore.p12" -validity 90 \
  -storepass "$pass" -keypass "$pass" \
  -dname 'CN=localhost, OU=EMS, O=UPCE, C=CZ' -ext "$san"
chmod 600 "$work/keystore.p12"
keytool -exportcert -rfc -alias ems-backend -keystore "$work/keystore.p12" \
  -storepass "$pass" -file "$work/certificate.pem"
chmod 644 "$work/certificate.pem"
java "$checker" "$host" "$work/keystore.p12"
mv -f "$work/keystore.p12" "$keystore"
mv -f "$work/certificate.pem" "$public_cert"
echo "Created private keystore and public certificate.pem in certs/."
echo "Android debug clients must explicitly trust certificate.pem and use a name/IP in SAN."
