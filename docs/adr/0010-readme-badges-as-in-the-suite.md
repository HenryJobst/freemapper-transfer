# 0010. README badges and AI cost as in the suite

Date: 2026-12-28
Status: Accepted

## Context

The other programs of the suite show version, downloads, commits, lines of code and AI cost in the README, with a
picture of the program. The user wants the same here. shields.io counts every file of a release, so checksums would
count as downloads. The work on this app has so far run in Claude Code sessions started in freemapper, and the cost
script assigns a session to the folder it started in.

## Decision

- `scripts/downloads.sh` counts only `freemapper-transfer-<tag>.apk`. The workflow `downloads-badge.yml` runs it daily
  and after a release and keeps the result on the branch `badges`, as in freemapper (its ADR 0177).
- `scripts/badges.sh` writes the badges in three rows. The version badge appears with the first released section of the
  changelog, because shields.io shows an error before that.
- The AI-cost badge comes from the script of claude-settings-helper, as in the other repositories. A sentence below it
  says where the cost of the app is counted, as in freemapper-core.

## Consequences

The release must name its APK `freemapper-transfer-<tag>.apk`, or the badge stays at 0. The workflow replaces the branch
`badges` on every run and needs `contents: write`. The cost badge shows 0 until a session starts in this repository.

Source: the user, 2026-12-28
