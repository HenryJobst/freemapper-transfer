# freemapper-transfer

[Website](https://freemapper.de/en/) · [Deutsche Fassung](README.md) · [Manual](docs/manual/en.md) · [Architecture](docs/architecture.md) · [Glossary](docs/glossary.md) · [Changelog](CHANGELOG.en.md) · [Contributing](CONTRIBUTING.en.md)

<!-- badges:start -->
[![CI](https://img.shields.io/github/actions/workflow/status/HenryJobst/freemapper-transfer/ci.yml?branch=main&label=CI)](https://github.com/HenryJobst/freemapper-transfer/actions/workflows/ci.yml) [![Tests](https://img.shields.io/badge/Tests-4-blue)](docs/tests.json) [![Hygiene](https://img.shields.io/badge/Hygiene-10-brightgreen)](scripts/check.sh) [![ADRs](https://img.shields.io/badge/ADRs-9-blue)](docs/adr/README.md) [![Android](https://img.shields.io/badge/Android-8%2B-blue)](app/build.gradle.kts) [![License](https://img.shields.io/badge/License-AGPL--3.0--or--later-blue)](LICENSE)
<!-- badges:end -->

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
