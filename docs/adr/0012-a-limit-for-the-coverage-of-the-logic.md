# 0012. A limit for the coverage of the logic

Date: 2026-12-28
Status: Accepted

## Context

ADR 0005 put coverage off until there was transfer logic. This logic decides whether work from the terrain counts as
sent. It is free of Android classes, so tests on the desktop reach it. The screens and the granted folder need a device.

## Decision

`scripts/check.sh coverage` reads the JaCoCo report of `./gradlew createDebugUnitTestCoverageReport`. The tests must
reach 90 % of the lines of `Folder`, `Projects`, `Protocol`, `ShareAddress` and `Transfer`. CI runs it after the tests.
Like `secrets` it is not among the gates that run without being named, because it needs a build.

## Consequences

`Releases` is left out: half of it is a request to GitHub, which a unit test must not send. The Android classes stay
unmeasured, and only a look at the app in the emulator or on a tablet finds a mistake there. A new file with logic must
be added to the list by hand.

Source: plan of 2026-12-27, tasks 7 and 8
