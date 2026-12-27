#!/bin/sh
# Stop hook: format the Kotlin files and block stopping while ktlint still complains, but never twice in a
# row (stop_hook_active), so an unfixable finding cannot lock the session.
input=$(cat)
case "$input" in
  *'"stop_hook_active":true'* | *'"stop_hook_active": true'*) exit 0 ;;
esac
cd "${CLAUDE_PROJECT_DIR:-.}" || exit 0
[ -n "$(git status --porcelain -- '*.kt' '*.kts')" ] || exit 0
./gradlew -q ktlintFormat 1>&2 || exit 2
