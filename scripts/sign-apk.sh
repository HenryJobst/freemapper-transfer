#!/usr/bin/env bash
# Signs an APK and checks that the signature is the one of docs/signing-certificate.sha256 (ADR 0013).
#
#   RELEASE_KEYSTORE_PASSWORD=… scripts/sign-apk.sh <keystore> <unsigned.apk> <signed.apk>
#
# APKSIGNER names the tool when it is not in the PATH.
set -euo pipefail
cd "$(dirname "$0")/.."

[ $# = 3 ] || { echo "usage: sign-apk.sh <keystore> <unsigned.apk> <signed.apk>" >&2; exit 2; }
record=${CERTIFICATE_RECORD:-docs/signing-certificate.sha256}
apksigner=${APKSIGNER:-apksigner}
[ -s "$record" ] || { echo "sign-apk.sh: $record is missing; run scripts/release-key.sh" >&2; exit 1; }

"$apksigner" sign --ks "$1" --ks-type PKCS12 --ks-key-alias release --ks-pass env:RELEASE_KEYSTORE_PASSWORD \
  --v4-signing-enabled false --out "$3" "$2"

found=$("$apksigner" verify --print-certs "$3" | sed -n 's/.*certificate SHA-256 digest: //p' | sort -u)
if [ "$found" != "$(cat "$record")" ]; then
  rm -f "$3"
  echo "sign-apk.sh: the APK is signed with $found, not with the key that $record names" >&2
  exit 1
fi
echo "signed $3 with $found"
