#!/usr/bin/env bash
# The gates that CI and a commit run over this repository (ADR 0005). They need no build; format, lint and tests are
# Gradle tasks (`./gradlew ktlintCheck lintDebug testDebugUnitTest`).
#
#   scripts/check.sh                 # all but `coverage` and `secrets`
#   scripts/check.sh typos links     # only these
#   scripts/check.sh tests --fix     # rewrite the test count in docs/tests.json
#
# Gates:
#   spdx       every Kotlin file starts with the licence line
#   typos      the English documents carry no misspelling (typos, `_typos.toml`)
#   links      internal links and anchors resolve (lychee, offline)
#   actions    every action in `.github/workflows` hangs on a commit
#   adr        `docs/adr/README.md` lists exactly the ADRs that exist
#   changelog  `CHANGELOG.de.md` and `CHANGELOG.md` match each other and the version of the app
#   languages  every bilingual document has its other half, and the app has the same texts in both languages
#   tests      `docs/tests.json` names the number of tests the sources declare
#   badges     the README badges match the repository's data
#   coverage   the unit tests reach the lines of the transfer logic; needs the report of Gradle (ADR 0012)
#   secrets    no secret in the history (gitleaks, `.gitleaks.toml`)
set -euo pipefail
cd "$(dirname "$0")/.."

failed=0
report() {
  echo "check.sh: $*" >&2
  failed=1
}

# Tracked files and new ones that are not ignored, so that a gate also sees what is about to be committed.
files() {
  git ls-files --cached --others --exclude-standard "$@"
}

gate_spdx() {
  local file
  while IFS= read -r file; do
    [ "$(head -n 1 "$file")" = '// SPDX-License-Identifier: AGPL-3.0-or-later' ] || report "no licence line in $file"
  done < <(files '*.kt' '*.kts')
}

gate_typos() {
  files '*.md' | grep -E '(^(README|CHANGELOG|CONTRIBUTING)\.md$|/en\.md|^AGENTS\.md|^CLAUDE\.md|^DESIGN\.md|^PRODUCT\.md|^docs/architecture\.md|^docs/adr/.*)$' |
    typos --config _typos.toml --force-exclude --format brief --file-list - || report "typos found a misspelling"
}

gate_links() {
  # Plans and specs are a record of how the code came to be; they name files as they stood then.
  files '*.md' | grep -v '^docs/superpowers/' | tr '\n' '\0' |
    xargs -0 lychee --offline --no-progress --include-fragments || report "a link does not resolve"
}

gate_actions() {
  local line value
  while IFS= read -r line; do
    value=$(sed -E 's/.*uses:[[:space:]]*//; s/[[:space:]]*#.*//' <<<"$line")
    [[ "$value" == ./* || "$value" =~ @[0-9a-f]{40}$ ]] || report "'$value' hangs on a tag, not on a commit"
  done < <(grep -hE '^[[:space:]]*(-[[:space:]]*)?uses:' .github/workflows/*.yml)
}

gate_adr() {
  local file name
  for file in docs/adr/[0-9]*.md; do
    grep -qF "]($(basename "$file"))" docs/adr/README.md || report "docs/adr/README.md has no row for $file"
  done
  while IFS= read -r name; do
    [ -f "docs/adr/$name" ] || report "docs/adr/README.md names $name, which does not exist"
  done < <(grep -oE '[0-9]{4}-[a-z0-9-]+\.md' docs/adr/README.md | sort -u)
}

gate_changelog() {
  local version de en
  version=$(sed -n 's/.*versionName = "\(.*\)"/\1/p' app/build.gradle.kts)
  de=$(grep -E '^## \[' CHANGELOG.de.md | sed -e 's/Unveröffentlicht/Unreleased/' -e 's/ - .*//')
  en=$(grep -E '^## \[' CHANGELOG.md | sed -e 's/ - .*//')
  [ "$de" = "$en" ] || report "CHANGELOG.de.md and CHANGELOG.md name different versions"
  # Before the first release there is only the open section.
  [ "$en" = '## [Unreleased]' ] || grep -qF "## [$version]" <<<"$en" || report "the changelogs have no section for $version"
}

gate_languages() {
  local name keys_de keys_en
  for name in README CHANGELOG CONTRIBUTING; do
    [ -f "$name.md" ] && [ -f "$name.de.md" ] || report "$name.md or $name.de.md is missing"
  done
  [ "$(grep -cE '^#+ ' docs/manual/de.md)" = "$(grep -cE '^#+ ' docs/manual/en.md)" ] ||
    report "docs/manual/de.md and en.md have different numbers of headings"
  keys_en=$(grep -oE '<string name="[^"]+"' app/src/main/res/values/strings.xml | sort)
  keys_de=$(grep -oE '<string name="[^"]+"' app/src/main/res/values-de/strings.xml | sort)
  [ "$keys_en" = "$keys_de" ] || report "values/strings.xml and values-de/strings.xml have different texts"
}

gate_tests() {
  local declared recorded
  declared=$(files 'app/src/test/*.kt' | tr '\n' '\0' | xargs -0 cat | grep -cE '^[[:space:]]*@Test')
  if [ "$fix" = 1 ]; then
    printf '{\n  "tests": %s\n}\n' "$declared" >docs/tests.json
  fi
  recorded=$(tr -dc '0-9' <docs/tests.json)
  [ "$declared" = "$recorded" ] ||
    report "the sources declare $declared tests, docs/tests.json says $recorded; run scripts/check.sh tests --fix"
}

gate_badges() {
  bash scripts/badges.sh --check || report "the README badges are out of date; run scripts/badges.sh"
}

# Lines of the logic without Android classes that the unit tests reach, from the report of
# ./gradlew createDebugUnitTestCoverageReport (ADR 0012).
gate_coverage() {
  local report_xml=app/build/reports/coverage/test/debug/report.xml result
  [ -f "$report_xml" ] || {
    report "$report_xml is missing; run ./gradlew createDebugUnitTestCoverageReport"
    return
  }
  result=$(python3 - "$report_xml" <<'PYTHON'
import sys
import xml.etree.ElementTree as tree

LEAST = {"Folder.kt": 90, "Projects.kt": 90, "Protocol.kt": 90, "ShareAddress.kt": 90, "Transfer.kt": 90}
seen = set()
for source in tree.parse(sys.argv[1]).getroot().iter("sourcefile"):
    name = source.get("name")
    if name not in LEAST:
        continue
    seen.add(name)
    lines = next(c for c in source.findall("counter") if c.get("type") == "LINE")
    covered, missed = int(lines.get("covered")), int(lines.get("missed"))
    percent = 100 * covered / (covered + missed)
    if percent < LEAST[name]:
        print(f"{name}: tests reach {percent:.0f} % of the lines, {LEAST[name]} % are needed")
for name in sorted(LEAST.keys() - seen):
    print(f"{name} is not in the report")
PYTHON
  ) || report "the coverage report cannot be read"
  [ -z "$result" ] || report "$result"
}

gate_secrets() {
  gitleaks git --config .gitleaks.toml --redact --no-banner --exit-code 1 || report "gitleaks found a secret"
}

fix=0
gates=()
for argument in "$@"; do
  if [ "$argument" = --fix ]; then fix=1; else gates+=("$argument"); fi
done
[ ${#gates[@]} -gt 0 ] || gates=(spdx typos links actions adr changelog languages tests badges)

for gate in "${gates[@]}"; do
  declare -F "gate_$gate" >/dev/null || {
    echo "check.sh: unknown gate '$gate'" >&2
    exit 2
  }
  "gate_$gate"
done

[ "$failed" = 0 ] || {
  echo "check.sh: failed" >&2
  exit 1
}
echo "check.sh: ok"
