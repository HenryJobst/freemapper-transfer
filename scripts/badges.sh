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

# Below 1000 the exact number, above it rounded down, so that not every commit changes the badge.
lines=$(git ls-files --cached --others --exclude-standard '*.kt' '*.kts' | tr '\n' '\0' | xargs -0 cat | wc -l | tr -d ' ')
if [ "$lines" -ge 1000 ]; then lines="$((lines / 1000))k%2B"; else lines="$((lines / 100 * 100))%2B"; fi

# shields.io has no version to show before the first release.
released=$(grep -cE '^## \[[0-9]' CHANGELOG.md || true)

block() {
  local licence=$1 version=$2 downloads=$3 file=$4 live=""
  [ "$released" = 0 ] ||
    live="[![$version]($shields/github/v/release/HenryJobst/freemapper-transfer?label=$version)]($repo/releases/latest) "
  live+="[![$downloads]($shields/endpoint?url=https://raw.githubusercontent.com/HenryJobst/freemapper-transfer/badges/$file)]($repo/releases)"
  live+=" [![Commits]($shields/github/commit-activity/t/HenryJobst/freemapper-transfer?label=Commits)]($repo/commits/main)"
  live+=" [![CI]($shields/github/actions/workflow/status/HenryJobst/freemapper-transfer/ci.yml?branch=main&label=CI)]($repo/actions/workflows/ci.yml)"
  printf '%s\n' "$live" "" \
    "[![Tests]($shields/badge/Tests-$tests-blue)](docs/tests.json) [![Kotlin LoC]($shields/badge/Kotlin_LoC-$lines-blue)](app/src) [![Hygiene]($shields/badge/Hygiene-$checks-brightgreen)](scripts/check.sh)" "" \
    "[![Android]($shields/badge/Android-8%2B-blue)](app/build.gradle.kts) [![ADRs]($shields/badge/ADRs-$decisions-blue)](docs/adr/README.md) [![$licence]($shields/badge/$licence-AGPL--3.0--or--later-blue)](LICENSE)"
}

failed=0
for document in README.md README.de.md; do
  if [ "$document" = README.de.md ]; then
    names=(Lizenz Version Downloads downloads.json)
  else
    names=(License version downloads downloads.en.json)
  fi
  new=$(BLOCK=$(block "${names[@]}") awk '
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
