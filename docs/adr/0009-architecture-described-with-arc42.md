# 0009. The architecture is described with arc42

Date: 2026-12-28
Status: Accepted

## Context

ADRs hold single decisions, and the approved design is a record of one day. Neither shows how the app is built now.
The user asked for a description after arc42.

## Decision

`docs/architecture.md` follows the twelve sections of the arc42 template, in English like the other technical
documents. Its diagrams are Mermaid, which GitHub draws from text. It says of each part whether it is built or
planned, and links to ADRs and glossary instead of repeating them.

## Consequences

A change that adds or moves a building block, a neighbour or a course of events changes this file in the same branch.
This is the first repository of the suite with an arc42 document.

Source: the user, 2026-12-28
