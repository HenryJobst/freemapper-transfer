# Releasing freemapper-transfer

For the maintainer. The reasons are in [ADR 0013](adr/0013-releases-are-signed-behind-an-approval.md).

## Once: the signing key

1. In a terminal: `scripts/release-key.sh`. It asks for a new password, writes the key to
   `~/.freemapper-transfer/release.p12`, notes its fingerprint in `docs/signing-certificate.sha256` and stores both
   secrets in the GitHub environment `release`.
2. Copy `release.p12` to two other places, one of them outside the house. Put the password into the password manager.
3. Commit `docs/signing-certificate.sha256`. The key itself never goes into the repository.

## Trying it

`gh workflow run release.yml` on `main` is a dry run. After the approval the signed APK is an artifact of the run for 3
days. Nothing is published.

## Each release

1. Raise `versionName` in `app/build.gradle.kts` and give both changelogs a section `## [x.y.z] - YYYY-MM-DD`. Run
   `scripts/badges.sh` and merge.
2. Try the transfer on a tablet with the APK of a dry run.
3. Tag the merged commit: `git tag vx.y.z && git push github vx.y.z`.
4. Approve the run under *Actions*. It publishes `freemapper-transfer-vx.y.z.apk` and its SHA-256.
5. Install the published APK over the one before and look whether the projects are still listed.
