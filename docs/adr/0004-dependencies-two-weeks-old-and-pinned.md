# 0004. Dependencies at least two weeks old, pinned and verified

Date: 2026-12-28
Status: Accepted

## Context

A compromised release is mostly found within days.

## Decision

A new version of a library, plugin or tool is used two weeks after its release at the earliest. Versions stand in
`gradle/libs.versions.toml`. Gradle checks every download against `gradle/verification-metadata.xml`, and the wrapper
checks Gradle itself. GitHub actions hang on commits.

## Consequences

Raising a version also means writing the checksums again (see CLAUDE.md). A security fix may be taken earlier, with a
note in the commit.

Source: the user, 2026-12-28; freemapper-print ADR 0006
