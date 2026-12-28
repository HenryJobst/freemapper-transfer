# freemapper-transfer

[Website](https://freemapper.de/en/) · [Deutsche Fassung](README.md) · [Manual](docs/manual/en.md) · [Architecture](docs/architecture.md) · [Glossary](docs/glossary.md) · [Changelog](CHANGELOG.en.md) · [Contributing](CONTRIBUTING.en.md)

<!-- badges:start -->
[![downloads](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/HenryJobst/freemapper-transfer/badges/downloads.en.json)](https://github.com/HenryJobst/freemapper-transfer/releases) [![Commits](https://img.shields.io/github/commit-activity/t/HenryJobst/freemapper-transfer?label=Commits)](https://github.com/HenryJobst/freemapper-transfer/commits/main) [![CI](https://img.shields.io/github/actions/workflow/status/HenryJobst/freemapper-transfer/ci.yml?branch=main&label=CI)](https://github.com/HenryJobst/freemapper-transfer/actions/workflows/ci.yml)

[![Tests](https://img.shields.io/badge/Tests-4-blue)](docs/tests.json) [![Kotlin LoC](https://img.shields.io/badge/Kotlin_LoC-200%2B-blue)](app/src) [![Hygiene](https://img.shields.io/badge/Hygiene-10-brightgreen)](scripts/check.sh)

[![Android](https://img.shields.io/badge/Android-8%2B-blue)](app/build.gradle.kts) [![ADRs](https://img.shields.io/badge/ADRs-10-blue)](docs/adr/README.md) [![License](https://img.shields.io/badge/License-AGPL--3.0--or--later-blue)](LICENSE)
<!-- badges:end -->

<!-- claude-cost:start -->
[![AI effort (Claude API): $0](https://img.shields.io/badge/AI%20effort%20%28Claude%20API%29-%240-8A2BE2)](docs/ai-cost/history.csv)
<!-- claude-cost:end -->
[What the number means](docs/ai-cost/README.md). So far the app has been written in sessions started in freemapper, and its cost is counted there.

[![Sponsor](https://img.shields.io/badge/Sponsor-GitHub%20Sponsors-EA4AAA?logo=githubsponsors&logoColor=white)](https://github.com/sponsors/HenryJobst)

<p align="center"><a href="docs/manual/en.md"><img src="docs/manual/images/connect-en.webp" alt="Start screen of the app on a tablet: a button to scan the code, below it a field for the address of the computer" width="760"></a><br><sub>The start screen on a tablet. A click opens the <a href="docs/manual/en.md">manual</a>.</sub></p>

freemapper-transfer is an Android app. It fetches a [freemapper](https://github.com/HenryJobst/freemapper) project from
the computer to the tablet and sends the changed files back. In the terrain you draw with
[OpenOrienteering Mapper](https://www.openorienteering.org/apps/mapper/), and you go on with it at the computer.

## Status

The app is in development, and there is no release yet. So far it reads the address of the computer from a QR code or
from the keyboard. Still missing:

- fetching the project into the folder `OOMapper`;
- sending the changed files back;
- the other end on the computer, the command `freemapper share`.

The app does not draw or merge parallel changes, and it needs neither a cloud nor Google services. A version for the
iPad is not planned.

## Building

You need a JDK 21 or newer and the Android SDK 36.

```sh
./gradlew ktlintCheck lintDebug testDebugUnitTest assembleDebug
```

The APK is then in `app/build/outputs/apk/debug/`. [CONTRIBUTING.en.md](CONTRIBUTING.en.md) has the rest.

## The suite

- [freemapper](https://github.com/HenryJobst/freemapper) makes the base map from official geodata and OpenStreetMap.
- freemapper-transfer takes it to the tablet and back.
- [freemapper-courseplan](https://github.com/HenryJobst/freemapper-courseplan) plans courses on the map.
- [freemapper-print](https://github.com/HenryJobst/freemapper-print) turns them into sheets ready to print.

## License

[AGPL-3.0-or-later](LICENSE). [THIRD_PARTY.md](THIRD_PARTY.md) lists the licenses of the libraries.
