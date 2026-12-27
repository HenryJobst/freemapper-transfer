# 0006. The scanner is part of the app

Date: 2026-12-28
Status: Accepted

## Context

The camera app of the user's tablet did not react to the QR code of the prototype.

## Decision

The app scans with `zxing-android-embedded`, which needs no Google services. It also reads light codes on a dark
ground. The address can be typed instead.

## Consequences

The app asks for the camera at the first scan. The library had its last release in 2021; if it stops working, only one
call has to be replaced.

Source: test with the user's tablet, 2026-12-28
