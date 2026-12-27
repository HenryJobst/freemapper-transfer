# 0005. The housekeeping gates of the suite

Date: 2026-12-28
Status: Accepted

## Context

freemapper, freemapper-print and freemapper-courseplan check licence line, spelling, links, action pins, ADR index and
changelogs with `scripts/check.sh`. The user wants the same for this repository.

## Decision

The script exists here with the same names and one more gate, `languages`. ktlint takes the place of rustfmt, Android
Lint and the Kotlin compiler with warnings as errors that of clippy. lefthook and CI run all of them.

## Consequences

The tools for complexity, coverage and mutants are left out for now. Coverage comes with the transfer logic. detekt,
the usual tool for complexity, had its last stable release in February 2025; its version 2 is still an alpha.

Source: the user, 2026-12-28
