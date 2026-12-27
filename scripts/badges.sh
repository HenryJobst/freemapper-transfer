#!/usr/bin/env bash
# Writes the README badges from the data the repository carries (ADR 0005).
#
#   scripts/badges.sh            # rewrite the blocks
#   scripts/badges.sh --check    # fail when a block is out of date
set -euo pipefail
cd "$(dirname "$0")/.."

tests=$(tr -dc '0-9' <docs/tests.json)
decisions=$(find docs/adr -name '[0-9]*.md' | wc -l | tr -d ' ')
checks=$(grep -c '^gate_[a-z]*()' scripts/check.sh)
sdk=$(sed -n 's/.*minSdk = //p' app/build.gradle.kts)
[ "$sdk" = 26 ] || { echo "badges.sh: name the Android version of minSdk $sdk here" >&2; exit 1; }

repo=https://github.com/HenryJobst/freemapper-transfer
shields=https://img.shields.io

block() {
  local licence=$1
  printf '%s\n' \
    "[![CI]($shields/github/actions/workflow/status/HenryJobst/freemapper-transfer/ci.yml?branch=main&label=CI)]($repo/actions/workflows/ci.yml) [![Tests]($shields/badge/Tests-$tests-blue)](docs/tests.json) [![Hygiene]($shields/badge/Hygiene-$checks-brightgreen)](scripts/check.sh) [![ADRs]($shields/badge/ADRs-$decisions-blue)](docs/adr/README.md) [![Android]($shields/badge/Android-8%2B-blue)](app/build.gradle.kts) [![$licence]($shields/badge/$licence-AGPL--3.0--or--later-blue)](LICENSE)"
}

failed=0
for document in README.md README.en.md; do
  [ "$document" = README.md ] && licence=Lizenz || licence=License
  new=$(BLOCK=$(block "$licence") awk '
    /<!-- badges:start -->/ { print; print ENVIRON["BLOCK"]; skip = 1; next }
    /<!-- badges:end -->/ { skip = 0 }
    !skip' "$document")
  if [ "${1:-}" = --check ]; then
    [ "$new" = "$(cat "$document")" ] || { echo "badges.sh: the badges in $document are out of date" >&2; failed=1; }
  else
    printf '%s\n' "$new" >"$document"
  fi
done
exit $failed
