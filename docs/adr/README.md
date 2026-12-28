# Architecture Decision Records

An ADR records one decision that shapes freemapper-transfer: what was decided, why, and what it costs if it turns
out wrong. The other programs of the suite keep their decisions in the same form.

## Numbering

ADRs are numbered from 0001 in the order the decisions were made. A number is never reused. The file name is
`NNNN-short-kebab-title.md`. A decision that replaces an older one gets a new ADR, and the old one changes its
status to `Superseded by NNNN`. Its text stays as it was.

## Template

```markdown
# NNNN. Title

Date: YYYY-MM-DD
Status: Accepted

## Context

What forced a decision: the facts, limits and data that were known.

## Decision

What was decided, in the active voice.

## Consequences

What follows from it, good and bad, and what it costs if the decision is wrong.

Source: spec, plan, commit or person
```

Keep an ADR between 10 and 30 lines. Write it in English and use the terms from `docs/glossary.md`.

## Index

| Number | Title | Status | Date |
|---|---|---|---|
| [0001](0001-a-companion-app-for-the-transfer.md) | A companion app that only transfers | Accepted | 2026-12-27 |
| [0002](0002-kotlin-and-material-components.md) | Kotlin with Material Components for Views | Accepted | 2026-12-27 |
| [0003](0003-glossary-first-english-code-bilingual-docs.md) | Glossary first, English code, bilingual docs | Accepted | 2026-12-28 |
| [0004](0004-dependencies-two-weeks-old-and-pinned.md) | Dependencies at least two weeks old, pinned and verified | Accepted | 2026-12-28 |
| [0005](0005-housekeeping-gates.md) | The housekeeping gates of the suite | Accepted | 2026-12-28 |
| [0006](0006-scanner-in-the-app.md) | The scanner is part of the app | Accepted | 2026-12-28 |
| [0007](0007-the-folder-oomapper-through-the-storage-access-framework.md) | The folder OOMapper through the Storage Access Framework | Accepted | 2026-12-28 |
| [0008](0008-the-signage-look-on-material-3.md) | The suite's signage look on Material 3 | Accepted | 2026-12-28 |
| [0009](0009-architecture-described-with-arc42.md) | The architecture is described with arc42 | Accepted | 2026-12-28 |
| [0010](0010-readme-badges-as-in-the-suite.md) | README badges and AI cost as in the suite | Accepted | 2026-12-28 |
| [0011](0011-what-counts-as-sent.md) | What counts as sent | Accepted | 2026-12-28 |
| [0012](0012-a-limit-for-the-coverage-of-the-logic.md) | A limit for the coverage of the logic | Accepted | 2026-12-28 |
| [0013](0013-releases-are-signed-behind-an-approval.md) | Releases are signed behind an approval | Accepted | 2026-12-28 |
