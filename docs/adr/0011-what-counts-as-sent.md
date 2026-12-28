# 0011. What counts as sent

Date: 2026-12-28
Status: Accepted

## Context

The app offers to delete a project only when nothing in it would be lost, and it sends only what changed. The desktop
replaces a file only when the tablet names the content its own file has, the base. An answer can get lost on the way
although the desktop took the files, and a return can wait there while freemapper works on the project.

## Decision

- Per file the app keeps two SHA-256: the base, and the content last sent. A file is unsent when its content is
  neither the one last sent nor, before the first return, the base.
- Files count as sent only after the desktop answered that it kept them, applied or waiting.
- Before sending, the app compares the list of the desktop with what it sent last. Where they agree, the desktop has
  taken it over, and it becomes the base. So the app needs no question about the state of an earlier return.
- Every fetch goes into a new folder. The app never writes into a folder that Mapper may have open.
- Deleting is offered only when no file is unsent, no fetched map is missing and every file can be
  read. Right before it deletes, the app lists the folder and reads the maps once more.

## Consequences

A lost answer costs a second transfer of the same files, which the desktop recognises. Folders pile up when the person never
deletes one. A file the desktop does not take blocks deleting; the person deletes such a folder with the
Files app.

Source: design approved by the user, 2026-12-27; `docs/transfer-protocol.md` in freemapper
