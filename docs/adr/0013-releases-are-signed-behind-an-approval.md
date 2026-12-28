# 0013. Releases are signed behind an approval

Date: 2026-12-28
Status: Accepted

## Context

Android installs an update only if the same key signed it and its version code is not lower. Whoever has the key can
publish an app that replaces this one. Whoever loses it can never update an installed app again. The app is given out as
an APK on GitHub, not through Google Play.

## Decision

- The maintainer makes the key with `scripts/release-key.sh` and keeps it with two backups. GitHub holds it as a secret
  of the environment `release`, which waits for the maintainer's approval and takes only `main` and tags `v*`.
- `release.yml` builds in a job without the key. A second job signs the finished APK with `apksigner`, so neither
  Gradle nor a plugin ever sees the key.
- `docs/signing-certificate.sha256` names the certificate. An APK signed with another key is not published.
- The version code is computed from the version: 1.2.3 is 10203. Minor and patch numbers stay below 100.
- A release is not marked as a pre-release on GitHub, because `releases/latest`, which the app asks, leaves those out. The
  README and the release notes say that the app is experimental.

## Consequences

A release needs one click by the maintainer. An app built by oneself has another signature and must be removed before
a release can be installed; the project folders stay, the app's list of them does not.

If the key is lost, the app needs a new id and everybody installs it anew.

Source: design of 2026-12-27; freemapper ADR 0094
