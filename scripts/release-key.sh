#!/usr/bin/env bash
# Makes the signing key of the app on the maintainer's computer and stores it as a secret of the GitHub
# environment `release` (ADR 0013, docs/releasing.md). Run it in a terminal; it asks for the password.
#
#   scripts/release-key.sh [folder]      # default: ~/.freemapper-transfer
#
# A key that exists is kept; the script then only checks the password and stores the secrets again.
set -euo pipefail
cd "$(dirname "$0")/.."

folder=${1:-$HOME/.freemapper-transfer}
keystore=$folder/release.p12
record=docs/signing-certificate.sha256
repo=HenryJobst/freemapper-transfer
fail() { echo "release-key.sh: $*" >&2; exit 1; }

command -v keytool >/dev/null || fail "keytool is missing; it comes with a JDK"
command -v gh >/dev/null || fail "gh is missing"
gh auth status >/dev/null 2>&1 || fail "gh is not logged in; run gh auth login"

read -rsp "Password of the signing key (at least 16 characters): " KEY_PASSWORD; echo
[ ${#KEY_PASSWORD} -ge 16 ] || fail "the password is shorter than 16 characters"
# keytool reads it from the environment, so that it is not in the list of processes.
export KEY_PASSWORD

if [ -e "$keystore" ]; then
  echo "Keeping the key $keystore"
else
  # Another key could not update an app that is already installed.
  [ ! -e "$record" ] || fail "$record names a key, but $keystore is missing; restore it from the backup"
  read -rsp "Once more: " again; echo
  [ "$KEY_PASSWORD" = "$again" ] || fail "the passwords differ"
  mkdir -p "$folder"
  chmod 700 "$folder"
  (umask 077 && keytool -genkeypair -keystore "$keystore" -storetype PKCS12 -storepass:env KEY_PASSWORD \
    -alias release -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=freemapper-transfer")
fi

certificate=$(mktemp)
trap 'rm -f "$certificate"' EXIT
keytool -exportcert -keystore "$keystore" -storepass:env KEY_PASSWORD -alias release -file "$certificate" >/dev/null 2>&1 ||
  fail "the key cannot be read; is the password right?"
fingerprint=$(openssl dgst -sha256 -r "$certificate" | cut -d ' ' -f 1)
if [ -e "$record" ]; then
  [ "$(cat "$record")" = "$fingerprint" ] || fail "$keystore is not the key that $record names"
else
  echo "$fingerprint" >"$record"
fi

openssl base64 -A -in "$keystore" | gh secret set RELEASE_KEYSTORE --env release -R "$repo"
printf '%s' "$KEY_PASSWORD" | gh secret set RELEASE_KEYSTORE_PASSWORD --env release -R "$repo"

echo
echo "Key:         $keystore"
echo "Fingerprint: $fingerprint (in $record; commit this file)"
echo "Now copy the key to two other places and the password into your password manager."
echo "Without them no update of the app can ever be published. GitHub does not give the secrets back."
