# 0003. Glossary first, English code, bilingual docs

Date: 2026-12-28
Status: Accepted

## Context

The suite is written for German mappers first and read by others too.

## Decision

New terms go into `docs/glossary.md` before the code; terms of freemapper's glossary keep their meaning. Code,
comments, ADRs and plans are English. README, CONTRIBUTING, changelog, manual and the texts of the app exist in German
and English.

## Consequences

Every change of a text is made twice. `scripts/check.sh languages` finds a missing half.

Source: the user, 2026-12-28; freemapper-print ADR 0003
