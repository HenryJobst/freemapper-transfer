# Mitmachen

[English version](CONTRIBUTING.en.md)

Fehler und Wünsche gehören in die [Issues](https://github.com/HenryJobst/freemapper-transfer/issues), auf Deutsch oder
Englisch. Bei einem Fehler helfen die Version der App, das Gerät mit seiner Android-Version und der genaue Text der
Meldung. Lass die Adresse mit dem Zugangsschlüssel weg.

## Änderungen einreichen

Wie die App aufgebaut ist, steht auf Englisch in der [Architektur](docs/architecture.md).

Besprich eine größere Änderung vorher in einem Issue. Danach:

1. Lege einen Branch an und halte die Änderung klein.
2. Schreibe Tests für die Logik. Sie laufen ohne Gerät mit `./gradlew testDebugUnitTest`.
3. Sieh dir geänderte Bildschirme hell, dunkel, mit großer Schrift und in beiden Sprachen an. Die Gestaltung
   beschreibt [DESIGN.md](DESIGN.md).
4. Trage die Änderung in `CHANGELOG.md` und `CHANGELOG.en.md` ein.
5. Lass die Prüfungen laufen und öffne einen Pull Request:

```sh
./gradlew ktlintFormat ktlintCheck lintDebug createDebugUnitTestCoverageReport
scripts/check.sh
scripts/check.sh coverage
```

`scripts/check.sh` braucht [typos](https://github.com/crate-ci/typos) und [lychee](https://lychee.cli.rs). Mit
`lefthook install` laufen die Prüfungen vor jedem Commit.

## Sprachen

Code, Kommentare und die [Entscheidungen](docs/adr/README.md) sind Englisch. README, Handbuch, Changelog und die Texte
der App gibt es auf Deutsch und Englisch. Wenn du nur eine Sprache kannst, schreib es in den Pull Request; die andere
ergänzen wir. Neue Fachbegriffe kommen zuerst ins [Glossar](docs/glossary.md).

Eine weitere Sprache für die App besteht aus einer Datei: Kopiere `app/src/main/res/values/strings.xml` nach
`values-<Sprachcode>/strings.xml` und übersetze die Texte.

## Lizenz deiner Beiträge

Beiträge stehen unter der Lizenz des Projekts, [AGPL-3.0-or-later](LICENSE). Übernimm nur Code, dessen Lizenz dazu passt,
und nenne die Quelle.
