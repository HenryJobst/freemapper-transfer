# freemapper-transfer: working rules

Android app of the freemapper suite, next to `../freemapper`, `../freemapper-courseplan` and `../freemapper-print`.
Remotes: `origin` = https://gitlab.jobst-server.de/henry/freemapper-transfer.git (private), `github` =
https://github.com/HenryJobst/freemapper-transfer.git (public). Push at own discretion, never force-push; nothing secret
or private goes into the repository. Read `docs/architecture.md`, `docs/glossary.md` and `docs/adr/README.md` before changing code. The design
and the plan are in freemapper under `docs/superpowers/` (2026-12-27, transfer).

- Kotlin, Android Views, Material Components (ADR 0002). Logic stays free of Android classes and has unit tests.
- Source code, specs, plans and ADRs are English. README, CONTRIBUTING, changelog, manual and the app's texts are German
  and English (ADR 0003). With the user, speak German.
- Glossary first: a new term gets its row in `docs/glossary.md` before or with its code.
- User-facing text goes through the `unslop` and `humanizer` skills before it is committed.
- Every significant decision gets an ADR in the same branch, every new or moved building block a change in
  `docs/architecture.md` (arc42, ADR 0009), every change a user notices an entry in both changelogs.
- Screens follow `PRODUCT.md`, `DESIGN.md` and the `impeccable` skill with its Android rules (ADR 0008). Look at each
  one in the emulator before it is done.
- `./gradlew ktlintCheck lintDebug testDebugUnitTest` and `scripts/check.sh` must pass; lefthook and CI run them (ADR
  0005). `./gradlew ktlintFormat` formats, `scripts/check.sh tests --fix` and `scripts/badges.sh` rewrite the numbers.
- A changed screen gets new pictures in `docs/manual/images/`, German and English; the README shows `connect-*.webp`.
- Do not edit the block between the `claude-cost` markers by hand (ADR 0010).
- Dependencies are at least two weeks old and verified (ADR 0004). After a change of a version run
  `GRADLE_USER_HOME=$(mktemp -d) ./gradlew --write-verification-metadata sha256 ktlintCheck lintDebug testDebugUnitTest assembleDebug`. With the
  usual cache Gradle leaves out files it already has, and CI fails. The command adds only
  the `aapt2` of your own system; the ones for Linux, macOS and Windows must all stand in the file.
- Never change the application id `de.freemapper.transfer`. The signing key never enters the repository.
- Commits: Conventional Commits in English, small logical units. One branch and pull request per larger group.
