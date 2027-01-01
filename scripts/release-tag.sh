#!/usr/bin/env bash
# Names the release for release.yml and checks the name against the version of the app and the changelogs.
#
#   DRY_RUN=true|false scripts/release-tag.sh
#
# A release takes the pushed tag (GITHUB_REF_NAME), which must be v<version>. A dry run is named after the version and
# needs no section in the changelogs. Prints the tag and writes TAG=<tag> to $GITHUB_ENV when that is set.
set -euo pipefail
cd "$(dirname "$0")/.."

version=$(sed -n 's/.*versionName = "\(.*\)"/\1/p' app/build.gradle.kts)
[[ "$version" =~ ^[0-9]+\.[0-9]{1,2}\.[0-9]{1,2}$ ]] || { echo "release-tag.sh: '$version' is not x.y.z" >&2; exit 1; }
tag=v$version
if [ "${DRY_RUN:-false}" != true ]; then
  [ "${GITHUB_REF_NAME:-}" = "$tag" ] ||
    { echo "release-tag.sh: the tag ${GITHUB_REF_NAME:-(none)} does not match version $version" >&2; exit 1; }
  for changelog in CHANGELOG.md CHANGELOG.de.md; do
    grep -qF "## [$version] - " "$changelog" || { echo "release-tag.sh: $changelog has no section for $version" >&2; exit 1; }
  done
fi
if [ -n "${GITHUB_ENV:-}" ]; then echo "TAG=$tag" >>"$GITHUB_ENV"; fi
echo "$tag"
