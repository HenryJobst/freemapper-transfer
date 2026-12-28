#!/usr/bin/env bash
# Counts the downloads of the app and prints a shields.io endpoint document (ADR 0010, freemapper ADR 0177).
#
#   scripts/downloads.sh owner/repo
#
# Only the APK of a release counts: `<repo>-<tag>.apk`. Checksums and signatures do not.
set -euo pipefail

repo=${1:?usage: downloads.sh owner/repo}
name=${repo#*/}

total=$(gh api --paginate "repos/$repo/releases" --jq "
  [.[].assets[] | select(.name | test(\"^$name-v[0-9][^/]*\\\\.apk\$\")) | .download_count]
  | add // 0" | awk '{ sum += $1 } END { print sum + 0 }')

printf '{"schemaVersion":1,"label":"%s","message":"%s","color":"blue"}\n' "${DOWNLOADS_LABEL:-Downloads}" "$total"
