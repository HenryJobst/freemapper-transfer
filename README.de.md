# freemapper-transfer

[Website](https://freemapper.de/de/) · [English version](README.md) · [Handbuch](docs/manual/de.md) · [Architektur](docs/architecture.md) · [Glossar](docs/glossary.md) · [Änderungen](CHANGELOG.de.md) · [Mitmachen](CONTRIBUTING.de.md)

<!-- badges:start -->
[![Version](https://img.shields.io/github/v/release/HenryJobst/freemapper-transfer?label=Version)](https://github.com/HenryJobst/freemapper-transfer/releases/latest) [![Downloads](https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/HenryJobst/freemapper-transfer/badges/downloads.json)](https://github.com/HenryJobst/freemapper-transfer/releases) [![Commits](https://img.shields.io/github/commit-activity/t/HenryJobst/freemapper-transfer?label=Commits)](https://github.com/HenryJobst/freemapper-transfer/commits/main) [![CI](https://img.shields.io/github/actions/workflow/status/HenryJobst/freemapper-transfer/ci.yml?branch=main&label=CI)](https://github.com/HenryJobst/freemapper-transfer/actions/workflows/ci.yml)

[![Tests](https://img.shields.io/badge/Tests-30-blue)](docs/tests.json) [![Kotlin LoC](https://img.shields.io/badge/Kotlin_LoC-2k%2B-blue)](app/src) [![Hygiene](https://img.shields.io/badge/Hygiene-11-brightgreen)](scripts/check.sh)

[![Android](https://img.shields.io/badge/Android-8%2B-blue)](app/build.gradle.kts) [![ADRs](https://img.shields.io/badge/ADRs-13-blue)](docs/adr/README.md) [![Lizenz](https://img.shields.io/badge/Lizenz-AGPL--3.0--or--later-blue)](LICENSE)
<!-- badges:end -->

<!-- claude-cost:start -->
[![KI-Aufwand (Claude API): 0 $](https://img.shields.io/badge/KI--Aufwand%20%28Claude%20API%29-0%20%24-8A2BE2)](docs/ai-cost/history.csv)
<!-- claude-cost:end -->
[Was die Zahl bedeutet](docs/ai-cost/README.md). Die App entsteht bisher in Sitzungen, die in freemapper gestartet wurden; ihr Aufwand zählt dort mit.

[![Unterstützen über GitHub Sponsors oder Ko-fi](https://img.shields.io/badge/Unterst%C3%BCtzen-GitHub%20Sponsors%20%C2%B7%20Ko--fi-EA4AAA?logo=githubsponsors&logoColor=white)](https://github.com/HenryJobst/freemapper/blob/main/README.de.md#projekt-unterstützen) [![freemapper auf Instagram](https://img.shields.io/badge/Instagram-%40freemapper-E4405F?logo=instagram&logoColor=white)](https://www.instagram.com/freemapper/) [![freemapper auf Facebook](https://img.shields.io/badge/Facebook-freemapper-0866FF?logo=facebook&logoColor=white)](https://www.facebook.com/profile.php?id=61598306338862)

<p align="center"><a href="docs/manual/de.md"><img src="docs/manual/images/overview-de.webp" alt="Drei Tablets: Die App liest den QR-Code am Rechner, OpenOrienteering Mapper zeigt die Karte des Parks Sanssouci zum Zeichnen, die App bietet an, die geänderte Karte zurückzuschicken" width="860"></a><br><sub>Vom Rechner aufs Tablet und zurück. Ein Klick öffnet das <a href="docs/manual/de.md">Handbuch</a>. Karte: © OpenStreetMap-Mitwirkende (ODbL), © GeoBasis-DE/LGB 2025, dl-de/by-2-0, Daten geändert.</sub></p>

freemapper-transfer ist eine Android-App. Sie holt ein Projekt von [freemapper](https://github.com/HenryJobst/freemapper)
vom Rechner auf das Tablet und schickt die geänderten Dateien zurück. Im Gelände zeichnest du mit
[OpenOrienteering Mapper](https://www.openorienteering.org/apps/mapper/), am Rechner arbeitest du damit weiter.

## Stand

Die [neueste Version](https://github.com/HenryJobst/freemapper-transfer/releases/latest) läuft ab Android 8; wie du sie
installierst, steht im [Handbuch](docs/manual/de.md#installieren). Sie kann

- sich per QR-Code oder mit Adresse und sechsstelligem Code mit dem Rechner verbinden;
- das Projekt in den Ordner `OOMapper` holen, jedes Mal in einen neuen Unterordner;
- nur die geänderten und neuen Dateien zurückschicken;
- ein Projekt vom Tablet löschen, wenn alles davon auf dem Rechner ist.

Am Rechner braucht sie freemapper ab Version 0.40.0 mit dem Befehl `freemapper share`.

Die App zeichnet nicht, führt gleichzeitige Änderungen nicht zusammen und braucht weder Cloud noch Google-Dienste.
Eine Version für das iPad ist nicht geplant.

Sie ist nur für die Weiterbearbeitung mit OpenOrienteering Mapper gedacht. Die von freemapper erzeugte
OCAD-Datei bearbeitest du mobil stattdessen mit der OCAD App weiter.

## Bauen

Nötig sind ein JDK ab Version 21 und das Android SDK 36.

```sh
./gradlew ktlintCheck lintDebug testDebugUnitTest assembleDebug
```

Die APK liegt danach in `app/build/outputs/apk/debug/`. Alles Weitere steht in [CONTRIBUTING.de.md](CONTRIBUTING.de.md).

## Die Suite

- [freemapper](https://github.com/HenryJobst/freemapper) erstellt die Grundkarte aus amtlichen Geodaten und OpenStreetMap.
- freemapper-transfer bringt sie auf das Tablet und zurück.
- [freemapper-courseplan](https://github.com/HenryJobst/freemapper-courseplan) plant Bahnen auf der Karte.
- [freemapper-print](https://github.com/HenryJobst/freemapper-print) macht daraus druckfertige Kartenblätter.

## Lizenz

[AGPL-3.0-or-later](LICENSE). Die Lizenzen der verwendeten Bibliotheken stehen in [THIRD_PARTY.md](THIRD_PARTY.md).
