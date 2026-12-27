# 0002. Kotlin with Material Components for Views

Date: 2026-12-27
Status: Accepted

## Context

The app has a handful of screens. The suite's own programs are written in Rust, which has no native Android interface.

## Decision

Kotlin, Android Views and Material Components, from Android 8 (API 26) on. No Compose, no Google services. The logic
of the transfer stays free of Android classes, so that it runs in unit tests on the desktop.

## Consequences

The suite has a second language and build tool. Nothing of freemapper-core can be used here; the protocol is the only
link.

Source: the design of freemapper-transfer, approved by the user on 2026-12-27 (freemapper, docs/superpowers/specs)
