# 0001. A companion app that only transfers

Date: 2026-12-27
Status: Accepted

## Context

Mappers correct a freemapper map in OpenOrienteering Mapper on an Android tablet. Today they copy every file by hand.
A folder sync such as Syncthing has to be set up on each device, and a browser download has to be unpacked by hand
each time.

## Decision

This app fetches a project from `freemapper share` on the desktop and sends changed files back. It does not draw,
merge parallel edits or use a cloud. The desktop command also serves a browser page, so the transfer works without the
app.

## Consequences

One more program with a signing key and yearly upkeep. If it is given up, users fall back to the browser.

Source: the design of freemapper-transfer, approved by the user on 2026-12-27 (freemapper, docs/superpowers/specs)
