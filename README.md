# freemapper-transfer

[Website](https://freemapper.de) · [English version](README.en.md) · [Handbuch](docs/manual/de.md) · [Architektur](docs/architecture.md) · [Glossar](docs/glossary.md) · [Änderungen](CHANGELOG.md) · [Mitmachen](CONTRIBUTING.md)

<!-- badges:start -->
[![CI](https://img.shields.io/github/actions/workflow/status/HenryJobst/freemapper-transfer/ci.yml?branch=main&label=CI)](https://github.com/HenryJobst/freemapper-transfer/actions/workflows/ci.yml) [![Tests](https://img.shields.io/badge/Tests-4-blue)](docs/tests.json) [![Hygiene](https://img.shields.io/badge/Hygiene-10-brightgreen)](scripts/check.sh) [![ADRs](https://img.shields.io/badge/ADRs-9-blue)](docs/adr/README.md) [![Android](https://img.shields.io/badge/Android-8%2B-blue)](app/build.gradle.kts) [![Lizenz](https://img.shields.io/badge/Lizenz-AGPL--3.0--or--later-blue)](LICENSE)
<!-- badges:end -->

freemapper-transfer ist eine Android-App. Sie holt ein Projekt von [freemapper](https://github.com/HenryJobst/freemapper)
vom Rechner auf das Tablet und schickt die geänderten Dateien zurück. Im Gelände zeichnest du mit
[OpenOrienteering Mapper](https://www.openorienteering.org/apps/mapper/), am Rechner arbeitest du damit weiter.

## Stand

Die App ist in Entwicklung, eine Veröffentlichung gibt es noch nicht. Bisher liest sie die Adresse des Rechners aus
einem QR-Code oder von der Tastatur. Es fehlen noch:

- das Projekt holen und in den Ordner `OOMapper` legen;
- die geänderten Dateien zurückschicken;
- die Gegenstelle am Rechner, der Befehl `freemapper share`.

Die App zeichnet nicht, führt gleichzeitige Änderungen nicht zusammen und braucht weder Cloud noch Google-Dienste.
Eine Version für das iPad ist nicht geplant.

## Bauen

Nötig sind ein JDK ab Version 21 und das Android SDK 36.

```sh
./gradlew ktlintCheck lintDebug testDebugUnitTest assembleDebug
```

Die APK liegt danach in `app/build/outputs/apk/debug/`. Alles Weitere steht in [CONTRIBUTING.md](CONTRIBUTING.md).

## Die Suite

- [freemapper](https://github.com/HenryJobst/freemapper) erstellt die Grundkarte aus amtlichen Geodaten und OpenStreetMap.
- freemapper-transfer bringt sie auf das Tablet und zurück.
- [freemapper-courseplan](https://github.com/HenryJobst/freemapper-courseplan) plant Bahnen auf der Karte.
- [freemapper-print](https://github.com/HenryJobst/freemapper-print) macht daraus druckfertige Kartenblätter.

## Lizenz

[AGPL-3.0-or-later](LICENSE). Die Lizenzen der verwendeten Bibliotheken stehen in [THIRD_PARTY.md](THIRD_PARTY.md).
