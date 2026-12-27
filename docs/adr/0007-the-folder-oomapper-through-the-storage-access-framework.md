# 0007. The folder OOMapper through the Storage Access Framework

Date: 2026-12-28
Status: Accepted

## Context

OpenOrienteering Mapper reads maps from the folder `OOMapper` in the shared storage. Access to all files is a
permission that Google Play restricts.

## Decision

The user grants the folder `OOMapper` once in Android's own dialog. The app reads and writes only there.

## Consequences

A prototype showed that Mapper opens and saves maps written this way: the returned map held one new object, and the
848 others were unchanged. If Android closes the old file access that Mapper itself uses, this app cannot help.

Source: prototype on the user's tablet, 2026-12-27
