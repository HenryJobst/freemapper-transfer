# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users
Mappers in orienteering who correct a base map in the terrain on an Android tablet with OpenOrienteering Mapper and go on
at the desktop. They use this app for a minute at the desk before they leave and a minute after they come back,
sometimes outdoors in sunlight or with cold fingers.

## Product Purpose
Fetch a freemapper project from the desktop and send the changed files back. Success: the map is where Mapper finds
it, and no fieldwork is ever lost.

## Operating Context
Talks to `freemapper share` in the same network. Part of the freemapper suite. German and English.

## Capabilities and Constraints
Scan a code or type an address, fetch, open Mapper, send back. No drawing, no merging, no cloud, no Google services.

## Brand Commitments
Name freemapper-transfer. The look is the suite's signage look (freemapper-print DESIGN.md, core ADR 0055). User-facing
text goes through the `unslop` and `humanizer` skills.

## Product Principles
1. One next step per screen.
2. Always say which files are safe on the desktop and which are only on this tablet.
3. Errors name what happened and what to do now.
4. Follow Android: Back, system font size, dark theme.

## Accessibility & Inclusion
Contrast at least WCAG AA, touch targets of 48 dp or more, TalkBack labels, readable at a font scale of 1.3 and more.
