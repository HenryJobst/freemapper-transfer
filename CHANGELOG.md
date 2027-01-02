# Changelog

[Deutsche Fassung](CHANGELOG.de.md)

All notable changes to freemapper-transfer, newest first. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Documentation

- The READMEs link to the freemapper accounts on Instagram and Facebook.
- The two badges for GitHub Sponsors and Ko-fi in the README are one now, "Support: GitHub Sponsors · Ko-fi".
- You can now also support the project through [Ko-fi](https://ko-fi.com/freemapper), without a GitHub account.
- The README and the manual now say that the app is only for going on in OpenOrienteering Mapper.

### Changed

- English comes first: `README.md`, `CHANGELOG.md` and the other documents are English, German is in `X.de.md`.

## [0.1.0] - 2026-12-28

The first version.

### Added

- The app fetches a project from the computer into the folder `OOMapper`, each time into a new subfolder, and checks every file.
- It sends the changed and new files back and says what the computer did with them.
- A project can be deleted from the tablet once all of it is on the computer.
- Once a day it asks GitHub for a new version. The menu has a switch for that.
- The app reads the address of the computer from a QR code with its own scanner. Without a camera you can type it together with the six-digit code. Only
  addresses of the local network are accepted.
- README and manual show pictures of the app; the README also shows downloads, lines of code and AI cost.
